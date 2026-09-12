import React, { useState, useMemo, useCallback } from "react";
import Link from "next/link";
import { menuitems } from "@/app/utils/menuitems"; // Update path as needed
import SearchIcon from "@mui/icons-material/SearchOutlined";
import {
  TextField,
  Box,
  Typography,
  List,
  ListItem,
  Collapse,
  InputAdornment,
} from "@mui/material";
import {
  ExpandLess,
  ExpandMore,
  KeyboardArrowRight,
} from "@mui/icons-material";
import { FiCommand } from "react-icons/fi";

// Filter function to handle search
const filterMenu = (items, searchTerm) => {
  if (!searchTerm) return items;

  return items.reduce((acc, item) => {
    const matches = item.title.toLowerCase().includes(searchTerm.toLowerCase());
    const childMatches = item.submenu
      ? filterMenu(item.submenu, searchTerm)
      : [];

    if (matches || childMatches.length > 0) {
      acc.push({
        ...item,
        submenu: childMatches,
      });
    }
    return acc;
  }, []);
};

// Component for rendering menu icons
// const MenuIcon = ({ icon }) => {
//   if (!icon) return null;
//   return icon.startsWith("/") ? (
//     <img src={icon} alt="" style={{ width: 18, marginRight: 10 }} />
//   ) : (
//     <SearchIcon style={{ width: 18, marginRight: 10 }} />
//   );
// };

const MenuIcon = ({ icon }) => {
  if (!icon) return null;

  // Check if the icon is a string (URL path) or a React component
  if (typeof icon === "string") {
    return icon.startsWith("/") ? (
      <img src={icon} alt="" style={{ width: 18, marginRight: 10 }} />
    ) : (
      <SearchIcon style={{ width: 18, marginRight: 10 }} />
    );
  }

  // If `icon` is a React component, render it directly
  return <span style={{ marginRight: 10 }}>{icon}</span>;
};

export default function SideNav() {
  const [searchTerm, setSearchTerm] = useState("");
  const [expandedMenus, setExpandedMenus] = useState({});

  // Memoized filtered menu items
  const filteredItems = useMemo(
    () => filterMenu(menuitems, searchTerm),
    [searchTerm]
  );

  // Stable callback for toggling submenus
  const toggleSubmenu = useCallback((path) => {
    setExpandedMenus((prev) => ({
      ...prev,
      [path]: !prev[path],
    }));
  }, []);

  // Recursive function to render menu items
  const renderMenu = useCallback(
    (items, level = 0) => {
      return items.map((item) => {
        const uniqueKey = item.path || item.title; // Use path or title as unique key
        const isExpanded = expandedMenus[uniqueKey];
        const hasSubmenu = item.submenu?.length > 0;

        return (
          <Box key={uniqueKey} sx={{ py: 1 }}>
            <ListItem
              // button={hasSubmenu}
              // component={hasSubmenu ? "div" : Link}
              // href={hasSubmenu ? undefined : item.to}
              component={!hasSubmenu && item.to ? Link : "div"}
              {...(!hasSubmenu && item.to ? { href: item.to } : {})}
              onClick={() => hasSubmenu && toggleSubmenu(uniqueKey)}
              sx={{
                px: 2,
                pl: 2 + level * 1.2,
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                transition: "background .12s ease, color .12s ease",
                borderLeft: "2px solid transparent",
                borderRadius: "4px",
                mx: 1,
                color: "#45645b",
                "&:hover": {
                  backgroundColor: "#e8f3ee",
                  color: "#173b36",
                },
                cursor: "pointer",
              }}
              role={hasSubmenu ? "button" : "listitem"}
              aria-expanded={hasSubmenu ? isExpanded : undefined}
            >
              <Box sx={{ display: "flex", alignItems: "center", flexGrow: 1 }}>
                {item.icon && <MenuIcon icon={item.icon} />}
                <Typography
                  component="span"
                  sx={{
                    fontWeight: 500,
                    color: isExpanded ? "#173b36" : "#45645b",
                    fontSize: "13.5px",
                    "&:hover": {
                      color: "#173b36",
                    },
                  }}
                >
                  {item.title}
                </Typography>
              </Box>
              {hasSubmenu && (
                <Typography sx={{ color: "#6B7280" }}>
                  {isExpanded ? <ExpandMore /> : <KeyboardArrowRight />}
                </Typography>
              )}
            </ListItem>

            {/* Render submenu if it exists */}
            {hasSubmenu && (
              <Collapse
                in={isExpanded}
                timeout={{ enter: 400, exit: 300 }}
                unmountOnExit
              >
                <Box sx={{ pl: 4, mt: 1 }}>
                  {renderMenu(item.submenu, level + 1)}
                </Box>
              </Collapse>
            )}
          </Box>
        );
      });
    },
    [expandedMenus, toggleSubmenu]
  );

  return (
    <Box
      className="scrollbars"
      sx={{
        position: "fixed",
        left: 0,
        height: "calc(100vh - 64px)",
        width: 232,
        backgroundColor: "#ffffff",
        color: "#45645b",
        overflowY: "auto",
        borderRight: "1px solid #dfe9e3",
      }}
    >
      {/* Search Box */}
      <Box
        sx={{
          height: 76,
          display: "flex",
          alignItems: "center",
          px: 2,
          borderBottom: "1px solid rgba(255,255,255,0.08)",
          position: "sticky",
          top: 0,
          backgroundColor: "#ffffff",
          zIndex: 1,
        }}
      >
        <TextField
          fullWidth
          size="small"
          placeholder="Find a screen"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          inputProps={{ "aria-label": "Find a screen" }}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon sx={{ fontSize: 16, color: "#8592A8" }} />
              </InputAdornment>
            ),
            endAdornment: (
              <InputAdornment position="end">
                <FiCommand size={13} color="#66748E" />
              </InputAdornment>
            ),
            sx: {
              height: 38,
              borderRadius: "5px",
              backgroundColor: "#f5f8f5",
              "& fieldset": { borderColor: "#dfe9e3" },
              "&:hover fieldset": { borderColor: "#9dc8b6" },
              "&.Mui-focused fieldset": { borderColor: "#238a78", borderWidth: 1 },
              "& input": {
                py: 0,
                fontSize: "0.78rem",
                color: "#173b36",
                "&::placeholder": { color: "#849792", opacity: 1 },
              },
            },
          }}
        />
      </Box>

      {/* Menu Items */}
      <Box>
        {filteredItems.length > 0 ? (
          <List sx={{ p: 0 }}>{renderMenu(filteredItems)}</List>
        ) : (
          <Box sx={{ px: 2, py: 3, textAlign: "center", color: "#9CA3AF" }}>
            <Typography variant="body2">No matching items found</Typography>
          </Box>
        )}
      </Box>
    </Box>
  );
}
