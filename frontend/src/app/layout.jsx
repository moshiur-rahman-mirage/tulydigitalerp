import '@/app/ui/global.css';
import { inter } from '@/app/ui/fonts';
import Breadcrumbs from './ui/breadcrumb/breadcrumb';
import { AuthProvider } from './utils/authProvider';
  // Import your AuthProvider

export default function RootLayout({ children }) {
  return (
    <html lang="en">
      <body className={`${inter.className} antialised`}>
        {/* Wrap the children with AuthProvider */}
        <AuthProvider>
          {children}
        </AuthProvider>
      </body>
    </html>
  );
}
