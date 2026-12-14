/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx,ts,tsx}"],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#f2f7f7',
          100: '#dcebec',
          500: '#1f6f78',
          600: '#185a61',
          700: '#13474d',
          900: '#0d2f33'
        },
        accent: '#c9a24d'
      },
      fontFamily: {
        sans: ['"Source Sans 3"', 'system-ui', 'sans-serif'],
        display: ['"DM Serif Display"', 'Georgia', 'serif']
      }
    },
  },
  plugins: [],
}
