"use client";

import { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useAuth } from "@/app/utils/authProvider"; 
import { List, ListItem, ListItemIcon, ListItemText, Collapse } from "@mui/material";
import { 
  Home as HomeIcon, 
  DocumentScanner as DocumentScannerIcon, 
  ExpandMore, 
  ExpandLess, 
  People as PeopleIcon 
} from "@mui/icons-material";

// Define navigation links
const links = [
  { name: "Home", href: "/dashboard", icon: <HomeIcon /> },
  {
    name:"Purchase",
    icon: <DocumentScannerIcon />,
    children:[
      { name: "Create Purchase", href: "/dashboard/purchase/purchase-create", icon: <DocumentScannerIcon /> },
      { name: "Purchase List", href: "/dashboard/purchase/purchase-list", icon: <DocumentScannerIcon /> }
  
    ]
  },
  { name: "Sell", href: "/dashboard/sell", icon: <DocumentScannerIcon /> },
  {
    name: "Ledger",
    icon: <DocumentScannerIcon />,
    children: [
      { name: "Adjustment", href: "/dashboard/ledger/adjustment" },
      { name: "Customer", href: "/dashboard/ledger/customer" },
      { name: "Supplier", href: "/dashboard/ledger/supplier" },
    ],
  },
  {
    name: "Master",
    icon: <PeopleIcon />,
    children: [
      { name: "Customer Master", href: "/dashboard/master/customer" },
      { name: "Products", href: "/dashboard/master/products" },
      { name: "Employee", href: "/dashboard/master/employee" },
      { name: "Users", href: "/dashboard/master/users" },
      { name: "Codes", href: "/dashboard/master/xcodes" },
    ],
  },
];

export default function NavLinks() {
  // const { authData } = useAuth(); 
  const token=localStorage.getItem("token");
  const pathname = usePathname();
  const [openSections, setOpenSections] = useState({});

  // Toggle open state for collapsible sections
  const toggleSection = (name) => {
    setOpenSections((prevState) => ({
      ...prevState,
      [name]: !prevState[name],
    }));
  };

  // Filter the links based on authentication status (hide protected links if not logged in)
  const filteredLinks = links.filter((link) => {
    if (link.protected && !token) {
      return false; // If link is protected and the user is not authenticated, hide it
    }
    return true;
  });

  return (
    <nav>
      <List>
        {filteredLinks.map((link) => {
          if (link.children) {
            return (
              <div key={link.name}>
                <ListItem button onClick={() => toggleSection(link.name)}>
                  <ListItemIcon>{link.icon}</ListItemIcon>
                  <ListItemText primary={link.name} />
                  {openSections[link.name] ? <ExpandLess /> : <ExpandMore />}
                </ListItem>
                <Collapse in={openSections[link.name]} timeout="auto" unmountOnExit>
                  <List component="div" disablePadding>
                    {link.children.map((child) => (
                      <ListItem
                        key={child.name}
                        component={Link}
                        href={child.href}
                        selected={pathname === child.href}
                        sx={{ pl: 4 }}
                      >
                          <ListItemIcon>{child.icon}</ListItemIcon>
                        <ListItemText primary={child.name} />
                      
                      </ListItem>
                    ))}
                  </List>
                </Collapse>
              </div>
            );
          }

          return (
            <ListItem
              key={link.name}
              component={Link}
              href={link.href}
              selected={pathname === link.href}
            >
              <ListItemIcon>{link.icon}</ListItemIcon>
              <ListItemText primary={link.name} />
            </ListItem>
          );
        })}
      </List>
    </nav>
  );
}
