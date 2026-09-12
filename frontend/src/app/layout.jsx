import '@/app/ui/global.css';
import { ibmPlexSans, ibmPlexMono } from '@/app/ui/fonts';
import Breadcrumbs from './ui/breadcrumb/breadcrumb';
import { AuthProvider } from './utils/authProvider';
  // Import your AuthProvider

export default function RootLayout({ children }) {
  return (
    <html lang="en">
      <body className={`${ibmPlexSans.className} ${ibmPlexMono.variable} antialised`}>
        {/* Wrap the children with AuthProvider */}
        <AuthProvider>
          {children}
        </AuthProvider>
      </body>
    </html>
  );
}
