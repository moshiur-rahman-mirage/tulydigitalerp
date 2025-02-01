export const menuitems = [
  {
    title: "Administration",
    icon: "/icons/admin.png",
    submenu: [
      {
        title: "Master Setup",
        submenu: [
          { title: "Business Profile", to: "/home/master/business" },
          { title: "Code Entry", to: "/home/master/codes" },
          { title: "Products", to: "/home/master/item" },
          { title: "Supplier", to: "/home/master/supplier" },
          { title: "Customer", to: "/home/master/customer" },
          { title: "Employee", to: "/home/master/employee" },
          { title: "User", to: "/home/master/user" },

        ],
      },
      {
        title: "Excel Upload",
        submenu: [
          { title: "Supplier Balance", to: "/home/excel/supplier" },
          { title: "Customer Balance", to: "/home/excel/customer" },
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

          { title: "Supplier Adjustment", to: "/home/Adjustment/Supplier-Adjustment" },
          { title: "Customer Adjustment", to: "/home/Adjustment/Customer-Adjustment" },
      
    ],
  },
  {
    title: "Reports",
    icon: "/icons/warehouse.png",
    submenu: [
      {
        title: "Date Wise Purchase Report",
        submenu: [
          { title: "Purchase", to: "/home/report/purchase/dateWisePurchaseReport" },
          { title: "Payment", to: "/home/reports/purchase/date-wise-payment" },
          { title: "Purchase Return", to: "/home/reports/purchase/date-wise-return" },
          { title: "Supplier Ledger", to: "/home/reports/purchase/supplier-ledger" },

        ],
      },
      {
        title: "Date Wise Sales Report",
        submenu: [
          { title: "Sales", to: "/home/reports/sales/date-wise-sales" },
          { title: "Collection", to: "/home/reports/sales/date-wise-collection" },
          { title: "Sales Return", to: "/home/reports/sales/date-wise-return" },
          { title: "Customer Ledger", to: "/home/reports/sales/customer-ledger" },
        ],
      },
      {
        title: "Date Wise Adjustment",
        submenu: [
          { title: "Customer Adjustment", to: "/home/reports/adjustment/customer-adjustment" },
          { title: "Supplier Adjustment", to: "/home/reports/adjustment/supplier-adjustment" },
          
        ],
      },
    ],
  },
];
