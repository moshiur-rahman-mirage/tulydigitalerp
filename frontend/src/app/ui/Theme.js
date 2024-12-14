import { createTheme } from "@mui/material";

const theme = createTheme({
  typography: {
    fontSize: 13, // Set the default font size globally
  },
  components: {
    MuiInputBase: {
      styleOverrides: {
        root: {
          fontSize: '14px', // For all input components
        },
      },
    },
    MuiTextField: {
      styleOverrides: {
        root: {
          fontSize: '13px', // For all TextField components
        },
      },
    },
  },
});

export default theme;