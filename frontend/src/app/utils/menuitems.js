export const menuitems = [
  {
    title: "Administration",
    icon: "/icons/admin.png",
    submenu: [
      {
        title: "Master Setup",
        submenu: [
          { title: "Code Entry", to: "/home/master/codes" },
          { title: "Products", to: "/home/master/item" },
          { title: "Supplier", to: "/home/master/supplier" },
          { title: "Customer", to: "/home/master/customer" },
          { title: "Employee", to: "/home/master/employee" },
          { title: "User", to: "/home/master/user" },

        ],
      },





    ],
  },
  {
    title: "Sales",
    icon: "/icons/warehouse.png",
    submenu: [
      {
        title: "Sales Entry",
        to: "/home/Sales/Sales-Entry",
      },
      {
        title: "Sales Return",
        to: "/home/Sales/Sales-Return",
      },
    ],
  },
  {
    title: "Inventory",
    icon: "/icons/warehouse.png",
    submenu: [
      {
        title: "Receive",
        submenu: [
          { title: "Product Receive", to: "/home/Inventory/Receive/Receive-Entry" }, // Add leading '/'
          { title: "Product Return", to: "/home/Inventory/Receive/Receive-Return" }, // Add leading '/'
        ],
      },
    ],
  },
];
