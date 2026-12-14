package com.sgms.member;

import com.sgms.common.BadRequestException;
import com.sgms.common.ResourceNotFoundException;
import com.sgms.user.Role;
import com.sgms.user.RoleRepository;
import com.sgms.user.User;
import com.sgms.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final MemberSlotRepository slotRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final BigDecimal defaultSlotAmount;

    public MemberService(MemberRepository memberRepository, MemberSlotRepository slotRepository,
                         UserRepository userRepository, RoleRepository roleRepository,
                         PasswordEncoder passwordEncoder,
                         @Value("${app.savings.default-amount-per-slot:10000}") BigDecimal defaultSlotAmount) {
        this.memberRepository = memberRepository;
        this.slotRepository = slotRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultSlotAmount = defaultSlotAmount;
    }

    @Transactional
    public MemberResponse createMember(MemberCreateRequest req, User createdBy) {
        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new BadRequestException("Email is required for member login");
        }
        String email = req.getEmail().toLowerCase().trim();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("A user with this email already exists");
        }

        Role memberRole = roleRepository.findByName("MEMBER")
                .orElseThrow(() -> new ResourceNotFoundException("MEMBER role not found"));

        User user = new User();
        user.setEmail(email);
        user.setFullName(req.getFullName().trim());
        user.setPhone(req.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(req.getInitialPassword()));
        user.setActive(true);
        user.setMustChangePassword(true);
        user.setRoles(Set.of(memberRole));
        user = userRepository.save(user);

        Member member = new Member();
        member.setUser(user);
        member.setMembershipNumber(nextMembershipNumber());
        member.setFullName(req.getFullName().trim());
        member.setPhoneNumber(req.getPhoneNumber());
        member.setEmail(email);
        member.setAddress(req.getAddress());
        member.setRegistrationDate(req.getRegistrationDate() != null ? req.getRegistrationDate() : LocalDate.now());
        member.setStatus("ACTIVE");
        member.setCreatedBy(createdBy);
        member = memberRepository.save(member);

        BigDecimal slotAmount = req.getMonthlyAmountPerSlot() != null ? req.getMonthlyAmountPerSlot() : defaultSlotAmount;
        for (int i = 1; i <= req.getNumberOfSlots(); i++) {
            MemberSlot slot = new MemberSlot();
            slot.setMember(member);
            slot.setSlotNumber(i);
            slot.setMonthlyAmount(slotAmount);
            slot.setActive(true);
            member.getSlots().add(slot);
        }
        member = memberRepository.save(member);
        return toResponse(member);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMember(Long id) {
        Member member = memberRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        return toResponse(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse getByUserId(Long userId) {
        Member member = memberRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        return toResponse(member);
    }

    @Transactional
    public MemberResponse addSlot(Long memberId, BigDecimal amount) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        int next = member.getSlots().stream().mapToInt(MemberSlot::getSlotNumber).max().orElse(0) + 1;
        MemberSlot slot = new MemberSlot();
        slot.setMember(member);
        slot.setSlotNumber(next);
        slot.setMonthlyAmount(amount != null ? amount : defaultSlotAmount);
        slot.setActive(true);
        slotRepository.save(slot);
        member.getSlots().add(slot);
        return toResponse(member);
    }

    @Transactional
    public MemberResponse updateStatus(Long memberId, String status) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        member.setStatus(status);
        memberRepository.save(member);
        return toResponse(member);
    }

    private synchronized String nextMembershipNumber() {
        // Simple sequential ID based on count; in production use a DB sequence.
        long next = memberRepository.count() + 1;
        String candidate;
        do {
            candidate = String.format("SG-%03d", next);
            next++;
        } while (memberRepository.existsByMembershipNumber(candidate));
        return candidate;
    }

    public MemberResponse toResponse(Member m) {
        MemberResponse r = new MemberResponse();
        r.setId(m.getId());
        r.setUserId(m.getUser() != null ? m.getUser().getId() : null);
        r.setMembershipNumber(m.getMembershipNumber());
        r.setFullName(m.getFullName());
        r.setPhoneNumber(m.getPhoneNumber());
        r.setEmail(m.getEmail());
        r.setAddress(m.getAddress());
        r.setRegistrationDate(m.getRegistrationDate());
        r.setStatus(m.getStatus());
        List<MemberSlot> slots = slotRepository.findByMemberId(m.getId());
        r.setSlotCount((int) slots.stream().filter(MemberSlot::isActive).count());
        r.setTotalMonthlyContribution(slots.stream().filter(MemberSlot::isActive)
                .map(MemberSlot::getMonthlyAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        r.setSlots(slots.stream().map(s -> {
            MemberResponse.SlotDto d = new MemberResponse.SlotDto();
            d.id = s.getId();
            d.slotNumber = s.getSlotNumber();
            d.monthlyAmount = s.getMonthlyAmount();
            d.active = s.isActive();
            return d;
        }).toList());
        return r;
    }
}
