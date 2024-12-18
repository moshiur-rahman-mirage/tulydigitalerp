import { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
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
  { name: "Home", href: "/home", icon: <HomeIcon /> },
  {
    name:"Inventory",
    icon: <DocumentScannerIcon />, 
    children:[
      { name: "Receive Entry", href: "/home/Inventory/Receive/Receive-Entry", icon: <DocumentScannerIcon /> },
      { name: "Receive Approval", href: "/home/Inventory/Receive/Receive-Approval", icon: <DocumentScannerIcon /> },
      // { name: "Purchase Return", href: "/home/purchase/purchase-return", icon: <DocumentScannerIcon /> },
      // { name: "Payment", href: "/home/purchase/purchase-payment", icon: <DocumentScannerIcon /> }
    ]
  },
  // {
  //   name:"Sell",
  //   icon: <DocumentScannerIcon />, 
  //   children:[
  //     { name: "Sell", href: "/home/sell/sell-entry", icon: <DocumentScannerIcon /> },
  //     { name: "Sales Return", href: "/home/sell/sales-return", icon: <DocumentScannerIcon /> },
  //     { name: "Money Receive", href: "/home/sell/money-receive", icon: <DocumentScannerIcon /> }
  //   ]
  // },
  // {
  //   name: "Ledger",
  //   icon: <DocumentScannerIcon />,
  //   children: [
  //     { name: "Adjustment", href: "/dashboard/ledger/adjustment" },
  //     { name: "Customer", href: "/dashboard/ledger/customer" },
  //     { name: "Supplier", href: "/dashboard/ledger/supplier" },
  //   ],
  // },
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
  const token = localStorage.getItem("token");
  const pathname = usePathname();
  const [openSections, setOpenSections] = useState({});
  const rong="black"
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
                <ListItem button="true" onClick={() => toggleSection(link.name)} sx={{ color: `${rong}` }}>
                  <ListItemIcon sx={{ color: `${rong}` }}>{link.icon}</ListItemIcon>
                  <ListItemText primary={link.name} sx={{ color: `${rong}` }} />
                  {openSections[link.name] ? <ExpandLess sx={{ color: `${rong}` }} /> : <ExpandMore sx={{ color: `${rong}` }} />}
                </ListItem>
                
                <Collapse in={openSections[link.name]} timeout="auto" unmountOnExit>
                  <List component="div" disablePadding>
                    {link.children.map((child) => (
                      <ListItem
                        key={child.name}
                        component={Link}
                        href={child.href}
                        selected={pathname === child.href}
                        sx={{ pl: 4, color: `${rong}` }}
                      >
                        <ListItemIcon sx={{ color: `${rong}` }}>{child.icon}</ListItemIcon>
                        <ListItemText primary={child.name} sx={{ color: `${rong}` }} />
                      </ListItem>
                    ))}
                  </List>
                </Collapse>
              </div>
            );
          }

          return (
            <ListItem
              button="true"
              key={link.name}
              component={Link}
              href={link.href}
              selected={pathname === link.href}
              sx={{ color: `${rong}` }}
            >
              <ListItemIcon sx={{ color: `${rong}` }}>{link.icon}</ListItemIcon>
              <ListItemText primary={link.name} sx={{ color: `${rong}` }} />
            </ListItem>
          );
        })}
      </List>
    </nav>
  );
}
