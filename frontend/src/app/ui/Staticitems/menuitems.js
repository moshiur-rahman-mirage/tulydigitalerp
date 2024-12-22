export const menuitems = [
  {
    title: "Administration",
    to: "/main/administrations", // Add leading '/'
    icon: "/icons/admin.png",
    submenu: [
      {
        title: "Master Setup",
        to: "/administrations/master", // Add leading '/'
        submenu: [
          { title: "Item", to: "/administrations/master/item" }, // Add leading '/'
          { title: "Supplier", to: "/administrations/master/supplier" }, // Add leading '/'
        ],
      },
      {
        title: "Codes & Parameters",
        to: "/administrations/codes", // Add leading '/'

        submenu: [
          { title: "Process Name", to: "/administrations/codes/processname" }, // Add leading '/'
          { title: "Store", to: "/administrations/codes/store" }, // Add leading '/'
        ],
      },
    ],
  },
  {
    title: "Employee Info",
    to: "/main/hr", // Add leading '/'
    icon: "/icons/employee.png",
    submenu: [
      { title: "Employee Information", to: "/hr/personalinfo" }, // Add leading '/'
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
