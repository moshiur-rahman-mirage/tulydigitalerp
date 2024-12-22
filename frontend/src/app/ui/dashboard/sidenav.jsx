import React, { useState } from "react";
import Link from "next/link";
import { menuitems } from "@/app/ui/Staticitems/menuitems"; // Update path as needed
import {
  TextField,
  Box,
  Typography,
  List,
  ListItem,
  Collapse,
} from "@mui/material";
import {
  ExpandLess,
  ExpandMore,
  KeyboardArrowRight,
} from "@mui/icons-material";

export default function SideNav() {
  const [searchTerm, setSearchTerm] = useState("");
  const [expandedMenus, setExpandedMenus] = useState({});

  const toggleSubmenu = (title) => {
    setExpandedMenus((prevState) => ({
      ...prevState,
      [title]: !prevState[title],
    }));
  };

  const filterMenu = (items, searchTerm) => {
    return items
      .map((item) => {
        const matches = item.title
          .toLowerCase()
          .includes(searchTerm.toLowerCase());
        const filteredSubmenu = item.submenu
          ? filterMenu(item.submenu, searchTerm)
          : [];
        if (matches || filteredSubmenu.length > 0) {
          return {
            ...item,
            submenu: filteredSubmenu,
          };
        }
        return null;
      })
      .filter(Boolean);
  };

  const renderMenu = (items) => {
    return items.map((item, index) => (
      <Box key={`${item.title}-${index}`} sx={{ py: 1 }}>
        <ListItem
          button
          onClick={() =>
            item.submenu?.length > 0 ? toggleSubmenu(item.title) : null
          }
          sx={{
            px: 2,
            justifyContent: "space-between",
            display: "flex",
            transition: "background-color 0.3s ease, padding 0.4s ease",
          }}
          disableGutters
        >
          <Link
            href={item.submenu?.length > 0 ? "#" : item.to}
            passHref
            legacyBehavior
          >
            <a
              className="text-gray-800 hover:text-blue-600 font-semibold fullWidth"
              onClick={(e) => {
                if (item.submenu?.length > 0) {
                  e.preventDefault();
                }
              }}
              style={{
                textDecoration: "none",
                fontWeight: 500,
                transition: "color 0.3s ease",
                color: expandedMenus[item.title] ? "#6376f5" : "#374151",
                display: "flex",
                alignItems: "center",
                
              }}
            >
              {item.icon && (
                <img
                  src={item.icon}
                  alt={`${item.title} icon`}
                  style={{ width: "18px", marginRight: "10px" }}
                />
              )}
              {item.title}
            </a>
          </Link>
          {item.submenu?.length > 0 && (
            <Typography
              sx={{
                cursor: "pointer",
                color: "#6B7280",
                "&:hover": { color: "#2563EB" },
              }}
            >
              {expandedMenus[item.title] ? (
                <ExpandMore />
              ) : (
                <KeyboardArrowRight />
              )}
            </Typography>
          )}
        </ListItem>
        {item.submenu && (
          <Collapse
            in={expandedMenus[item.title]}
            timeout={{ enter: 400, exit: 300 }}
            unmountOnExit
          >
            <Box sx={{ pl: 4, mt: 1, transition: "all 0.4s ease" }}>
              {renderMenu(item.submenu)}
            </Box>
          </Collapse>
        )}
      </Box>
    ));
  };

  const filteredItems = filterMenu(menuitems, searchTerm);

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
      {/* Search Input */}
      <Box
        sx={{
          px: 2,
          py: 2,
          backgroundColor: "#F3F4F6",
          borderBottom: "1px solid #E0E0E0",
        }}
      >
        <TextField
          placeholder="Search Items..."
          variant="outlined"
          size="small"
          fullWidth
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          sx={{
            "& .MuiOutlinedInput-root": {
              backgroundColor: "#fff",
              borderRadius: 1,
            },
            "& .MuiOutlinedInput-notchedOutline": {
              borderColor: "#D1D5DB",
            },
            "& .MuiOutlinedInput-root.Mui-focused .MuiOutlinedInput-notchedOutline":
              {
                borderColor: "#2563EB",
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
