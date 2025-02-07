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
                pl: 2 + level * (-0.8), // Indent based on nesting level
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                transition: "all 0.3s ease",
                "&:hover": {
                  backgroundColor: "#f5f5f5",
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
                    color: isExpanded ? "#6376f5" : "#374151",
                    "&:hover": {
                      color: "#2563EB",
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
        width: 250,
        backgroundColor: "#fff",
        boxShadow: 1,
        overflowY: "auto",
      }}
    >
      {/* Search Box */}
      <Box
        sx={{
          height: 64,
          display: "flex",
          alignItems: "center",
          px: 2,
          borderBottom: 1,
          borderColor: "divider",
          position: "sticky",
          top: 0,
          backgroundColor: "background.paper",
          zIndex: 1,
        }}
      >
        <TextField
          fullWidth
          size="small"
          placeholder="Search..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon fontSize="small" />
              </InputAdornment>
            ),
            sx: {
              borderRadius: 1,
              "& input": {
                py: 1.2,
                fontSize: "0.875rem",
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
