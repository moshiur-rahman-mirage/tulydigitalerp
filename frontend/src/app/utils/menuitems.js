import {
  AdminPanelSettings,
  SettingsApplications,
  Business,
  Code,
  Inventory,
  LocalShipping,
  People,
  Badge,
  Person,
  UploadFile,
  AccountBalance,
  AccountBalanceWallet,
  PointOfSale,
  Receipt,
  AttachMoney,
  AssignmentReturn,
  MoveToInbox,
  Payment,
  KeyboardReturn,
  Tune,
  BuildCircle,
  Assessment,
  Description,
  SyncAlt,
  PublishedWithChanges,
  DashboardOutlined
} from '@mui/icons-material';

export const menuitems = [
  {
    title: "Dashboard",
    icon: <DashboardOutlined />,
    to: "home"
  },
  {
    title: "Administration",
    icon: <AdminPanelSettings />, // ✅ Fixed icon assignment
    submenu: [
      {
        title: "Master Setup",
        icon: <SettingsApplications />,
        submenu: [
          { title: "Business Profile", to: "/home/master/business", icon: <Business /> },
          { title: "Code Entry", to: "/home/master/codes", icon: <Code /> },
          { title: "Products", to: "/home/master/item", icon: <Inventory /> },
          { title: "Supplier", to: "/home/master/supplier", icon: <LocalShipping /> },
          { title: "Customer", to: "/home/master/customer", icon: <People /> },
          { title: "Employee", to: "/home/master/employee", icon: <Badge /> },
          { title: "User", to: "/home/master/user", icon: <Person /> },
        ],
      },
      {
        title: "Excel Upload",
        icon: <UploadFile />,
        submenu: [
          { title: "Supplier Balance", to: "/home/excel/supplier", icon: <AccountBalance /> },
          { title: "Customer Balance", to: "/home/excel/customer", icon: <AccountBalanceWallet /> },
        ],
      },
    ],
  },
  {
    title: "Sales",
    icon: <PointOfSale />,
    submenu: [
      { title: "Invoice Entry", to: "/home/Sales/Invoice-Entry", icon: <Receipt /> },
      { title: "Collection Entry", to: "/home/Sales/Collection", icon: <AttachMoney /> },
      { title: "Sales Return", to: "/home/Sales/Sales-Return", icon: <AssignmentReturn /> },
    ],
  },
  {
    title: "Inventory",
    icon: <Inventory />,
    submenu: [
      { title: "Receive", to: "/home/Inventory/Receive", icon: <MoveToInbox /> },
      { title: "Payment", to: "/home/Inventory/Payment", icon: <Payment /> },
      { title: "Return", to: "/home/Inventory/Return", icon: <KeyboardReturn /> },
    ],
  },
  {
    title: "Adjustment",
    icon: <SyncAlt />,
    submenu: [
      { title: "Supplier Adjustment", to: "/home/Adjustment/Supplier-Adjustment", icon: <AccountBalanceWallet /> },
      { title: "Customer Adjustment", to: "/home/Adjustment/Customer-Adjustment", icon: <PublishedWithChanges /> },
    ],
  },
  {
    title: "Reports",
    icon: <Assessment />,
    submenu: [
      { title: "Date Wise Purchase", to: "/home/report/dateWisePurchaseReport", icon: <Description /> },
      { title: "Date Wise Payment", to: "/home/report/dateWisePayment", icon: <Description /> },
      { title: "Date Wise Purchase Return", to: "/home/report/dateWisePurchaseReturn", icon: <Description /> },
      { title: "Date Wise Sales", to: "/home/report/dateWiseSales", icon: <Description /> },
      { title: "Date Wise Sales Return", to: "/home/report/dateWiseSalesReturn", icon: <Description /> },
      { title: "Date Wise Supplier Ledger", to: "/home/report/supplierLedger", icon: <Description /> },
      { title: "Date Wise Customer Ledger", to: "/home/report/customerLedger", icon: <Description /> },
      { title: "Customer Adjustment", to: "/home/report/customerAdjustment", icon: <Description /> },
      { title: "Supplier Adjustment", to: "/home/report/supplierAdjustment", icon: <Description /> },
    ],
  },
];
