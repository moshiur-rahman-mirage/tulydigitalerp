
export function generateCustomLabels(menuItems) {
  const customLabels = {};

  function traverse(items) {
    for (const item of items) {
      if (item.to) {
        const key = item.to.split("/").filter(Boolean).pop(); 
        customLabels[key] = item.title;
      }
      if (item.submenu) {
        traverse(item.submenu);
      }
    }
  }

  traverse(menuItems);
  return customLabels;
}


