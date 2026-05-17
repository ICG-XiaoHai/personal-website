/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', 'Noto Sans SC', 'sans-serif'],
      },
      colors: {
        primary: {
          light: '#38bdf8',   // sky-400
          DEFAULT: '#38bdf8',
          dark: '#7dd3fc',    // sky-300 (dark mode)
        },
        accent: {
          light: '#f59e0b',   // amber-500
          dark: '#fbbf24',    // amber-400
        },
      },
      borderRadius: {
        'card': '1rem',
        'btn': '0.5rem',
      },
      boxShadow: {
        'card': '0 4px 12px rgba(0,0,0,0.03)',
        'card-hover': '0 8px 24px rgba(0,0,0,0.08)',
      },
      animation: {
        'spin-slow': 'spin 8s linear infinite',
        'fade-in-up': 'fadeInUp 0.3s cubic-bezier(0.2, 0.9, 0.4, 1.1)',
        'fade-in': 'fadeIn 0.2s cubic-bezier(0.2, 0.9, 0.4, 1.1)',
      },
      keyframes: {
        fadeInUp: {
          '0%': { opacity: '0', transform: 'translateY(10px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        fadeIn: {
          '0%': { opacity: '0' },
          '100%': { opacity: '1' },
        },
      },
      transitionTimingFunction: {
        'bounce-sm': 'cubic-bezier(0.2, 0.9, 0.4, 1.1)',
      },
    },
  },
  plugins: [
    require('@tailwindcss/typography'),
  ],
}
