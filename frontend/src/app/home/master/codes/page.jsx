// "use client"

import BesicXcodes from "@/app/ui/sharedcomponent/BesicXcodes";

export default function ItemGroup() {
  try {
    return <BesicXcodes title="Item Group" xtype="Item Group" />;
  } catch (error) {
    console.error("Error in BesicXcodes:", error);
    return <div>Error loading the page.</div>;
  }
}