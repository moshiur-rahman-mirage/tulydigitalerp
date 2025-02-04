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

      { title: "Date Wise Purchase", to: "/home/report/dateWisePurchaseReport" },
      { title: "Date Wise Payment", to: "/home/report/dateWisePayment" },
      { title: "Date Wise Purchase Return", to: "/home/report/dateWisePurchaseReturn" },
      { title: "Date Wise Sales", to: "/home/report/dateWiseSales" },
      { title: "Date Wise Sales Return", to: "/home/report/dateWiseSalesReturn" },
      { title: "Date Wise Supplier Ledger", to: "/home/report/supplierLedger" },
      { title: "Date Wise Customer Ledger", to: "/home/report/customerLedger" },
      { title: "Customer Adjustment", to: "/home/report/customerAdjustment" },
      { title: "Supplier Adjustment", to: "/home/report/supplierAdjustment" },

    ],
  },
];
