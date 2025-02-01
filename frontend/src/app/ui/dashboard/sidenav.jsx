import React, { useState } from "react";
import Link from "next/link";
import { menuitems } from "@/app/utils/menuitems"; // Update path as needed
import SearchIcon from '@mui/icons-material/SearchOutlined';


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
          button={!!item.submenu?.length}
          component={item.submenu?.length ? "div" : Link}
          href={item.submenu?.length ? undefined : item.to}
          onClick={() => item.submenu?.length > 0 && toggleSubmenu(item.title)}
          sx={{
            px: 2,
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            transition: "all 0.3s ease",
            "&:hover": {
              backgroundColor: "#f5f5f5",
            },
            cursor: "pointer",
          }}
          disableGutters
        >
          <Box sx={{ display: "flex", alignItems: "center", flexGrow: 1 }}>
            {item.icon && (
              <img
                src={item.icon}
                alt={`${item.title} icon`}
                style={{ width: "18px", marginRight: "10px" }}
              />
            )}
            <Typography
              component="span"
              sx={{
                fontWeight: 500,
                color: expandedMenus[item.title] ? "#6376f5" : "#374151",
                "&:hover": {
                  color: "#2563EB",
                },
              }}
            >
              {item.title}
            </Typography>
          </Box>
          {item.submenu?.length > 0 && (
            <Typography sx={{ color: "#6B7280" }}>
              {expandedMenus[item.title] ? (
                <ExpandMore />
              ) : (
                <KeyboardArrowRight />
              )}
            </Typography>
          )}
        </ListItem>

        {/* Keep existing Collapse component */}
        {item.submenu && (
          <Collapse
            in={expandedMenus[item.title]}
            timeout={{ enter: 400, exit: 300 }}
            unmountOnExit
          >
            <Box sx={{ pl: 4, mt: 1 }}>{renderMenu(item.submenu)}</Box>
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
      {/* <Box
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
      </Box> */}
      <Box
        sx={{
          height: 64, // Match breadcrumb height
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
