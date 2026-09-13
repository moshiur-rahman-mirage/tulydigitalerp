import { createTheme } from "@mui/material";

const theme = createTheme({
  palette: {
    primary: { main: '#0E7C6B', dark: '#0A5F52', contrastText: '#FFFFFF' },
    success: { main: '#1E7A46' },
    background: { default: '#F5F6F3', paper: '#FFFFFF' },
    text: { primary: '#1B2230', secondary: '#66707D' },
  },
  typography: {
    fontFamily: "var(--font-erp-ui), 'Segoe UI', sans-serif",
    fontSize: 13,
  },
  components: {
    MuiInputBase: {
      styleOverrides: {
        root: {
          fontSize: '13px',
        },
      },
    },
    MuiTextField: {
      styleOverrides: {
        root: {
          fontSize: '13px',
        },
      },
    },
      MuiTableCell: {
        styleOverrides: {
          root: {
            borderColor: '#DFE2DA',
          },
        },
      },
    
  },
});

export default theme;