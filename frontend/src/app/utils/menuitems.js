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
        title: "Invoice Entry",
        to: "/home/Sales/Invoice-Entry",
      },
      {
        title: "Collection Entry",
        to: "/home/Sales/Collection",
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

          { title: "Receive", to: "/home/Inventory/Receive" }, // Add leading '/'
          { title: "Payment", to: "/home/Inventory/Payment" },
          { title: "Return", to: "/home/Inventory/Return" }, // Add leading '/'
        
      
    ],
  },
  {
    title: "Adjustment",
    icon: "/icons/warehouse.png",
    submenu: [

          { title: "Payable", to: "/home/Adjustment/Payable" },
          { title: "Receivable", to: "/home/Adjustment/Receivable" },
      
    ],
  },
];
