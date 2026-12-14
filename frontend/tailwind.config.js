/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        brand: {
          DEFAULT: "#054CFF",
          dark: "#0339C4",
          light: "#3B76FF",
          soft: "#E8EDFF",
          wash: "#F4F6FF",
        },
        gold: {
          DEFAULT: "#FFD700",
          dark: "#F2C200",
          soft: "#FFF7CC",
        },
        ink: {
          DEFAULT: "#262B40",
          muted: "#626784",
          light: "#9AA0B5",
        },
        line: "#E3E6F5",
        surface: "#F6F7FB",
        success: "#15803D",
        danger: "#DC2626",
      },
      fontFamily: {
        sans: ["Asap", "Inter", "Segoe UI", "system-ui", "sans-serif"],
      },
      boxShadow: {
        card: "0 2px 10px rgba(38, 43, 64, 0.06)",
        float: "0 12px 30px rgba(5, 76, 255, 0.18)",
      },
      borderRadius: {
        xl2: "1.25rem",
      },
    },
  },
  plugins: [],
};
