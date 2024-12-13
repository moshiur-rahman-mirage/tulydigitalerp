import '@/app/ui/global.css';
import { inter } from '@/app/ui/fonts';
import Breadcrumbs from './ui/breadcrumb/breadcrumb';
export default function RootLayout({children}) {
  return (
    <html lang="en">
    
      <body className={`${inter.className} antialised`}>{children}</body>
    </html>
  );
}
