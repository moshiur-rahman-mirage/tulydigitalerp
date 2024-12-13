"use client";

import { useState } from "react";
import {
  UserGroupIcon,
  HomeIcon,
  DocumentDuplicateIcon,
  ChevronDownIcon,
  ChevronRightIcon,
} from "@heroicons/react/24/outline";
import Link from "next/link";
import { usePathname } from "next/navigation";
import clsx from "clsx";

// Define navigation links
const links = [
  { name: "Home", href: "/dashboard", icon: HomeIcon },
  { name: "Purchase", href: "/dashboard/purchase", icon: DocumentDuplicateIcon },
  { name: "Sell", href: "/dashboard/sell", icon: DocumentDuplicateIcon },
  {
    name: "Ledger",
    icon: DocumentDuplicateIcon,
    children: [
      { name: "Adjustment", href: "/dashboard/ledger/adjustment" },
      { name: "Customer", href: "/dashboard/ledger/customer" },
      { name: "Supplier", href: "/dashboard/ledger/supplier" },
    ],
  },
  {
    name: "Master",
    icon: UserGroupIcon,
    children: [
      { name: "Customer Master", href: "/dashboard/master/customer" },
      { name: "Products", href: "/dashboard/master/products" },
      { name: "Employee", href: "/dashboard/master/employee" },
      { name: "Users", href: "/dashboard/master/users", icon: UserGroupIcon },
      { name: "Codes", href: "/dashboard/master/xcodes", icon: UserGroupIcon },
    ],
  },
 
  
];

export default function NavLinks() {
  const pathname = usePathname();
  const [openSections, setOpenSections] = useState({});

  // Toggle open state for collapsible sections
  const toggleSection = (name) => {
    setOpenSections((prevState) => ({
      ...prevState,
      [name]: !prevState[name],
    }));
  };

  return (
    <nav>
      {links.map((link) => {
        const LinkIcon = link.icon;

        if (link.children) {
          // Render collapsible parent links with children
          return (
            <div key={link.name}>
              <button
                onClick={() => toggleSection(link.name)}
                className={clsx(
                  "flex w-full items-center justify-between rounded-md p-3 text-sm font-medium text-gray-700 hover:bg-sky-100 hover:text-blue-600",
                  {
                    "bg-sky-100 text-blue-600": link.children.some(
                      (child) => pathname === child.href
                    ),
                  }
                )}
              >
                <div className="flex items-center gap-2">
                  <LinkIcon className="w-6" />
                  <p>{link.name}</p>
                </div>
                {openSections[link.name] ? (
                  <ChevronDownIcon className="w-4" />
                ) : (
                  <ChevronRightIcon className="w-4" />
                )}
              </button>
              {openSections[link.name] && (
                <div className="ml-6">
                  {link.children.map((child) => (
                    <Link
                      key={child.name}
                      href={child.href}
                      className={clsx(
                        "block rounded-md p-2 text-sm text-gray-700 hover:bg-sky-100 hover:text-blue-600",
                        { "text-blue-600": pathname === child.href }
                      )}
                    >
                      {child.name}
                    </Link>
                  ))}
                </div>
              )}
            </div>
          );
        }

        // Render regular links
        return (
          <Link
            key={link.name}
            href={link.href}
            className={clsx(
              "flex items-center gap-2 rounded-md p-3 text-sm font-medium text-gray-700 hover:bg-sky-100 hover:text-blue-600",
              { "bg-sky-100 text-blue-600": pathname === link.href }
            )}
          >
            <LinkIcon className="w-6" />
            <p>{link.name}</p>
          </Link>
        );
      })}
    </nav>
  );
}
