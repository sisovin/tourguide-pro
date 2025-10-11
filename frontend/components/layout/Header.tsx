import React from "react";
import Link from 'next/link'


type NavItem = { label: string; href: string };

interface HeaderProps {
  title?: string;
  subtitle?: string;
  nav?: NavItem[];
  className?: string;
  children?: React.ReactNode;
}

export default function Header({
  title = "TourGuide Pro",
  subtitle = "Your one-stop solution for all tour needs",
  nav = [
    { label: "Home", href: "/" },
    { label: "About", href: "/about" },
    { label: "Tours", href: "/tours" },
    { label: "Guides", href: "/guides" },
    { label: "Videos", href: "/videos" },
    { label: "Gallery", href: "/gallery" },
    { label: "Contact", href: "/contact" }
  ],
  className = "",
  children,
}: HeaderProps): React.ReactElement {
  return (
    <header className={`bg-white shadow-sm border-b ${className}`}>
      <nav className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          <div className="flex items-center">
            <div className="flex-shrink-0">
              <Link href="/" className="text-xl font-bold text-gray-900">
                {title}
              </Link>
              {subtitle && <div className="text-sm text-gray-500">{subtitle}</div>}
            </div>

            <div className="hidden md:block ml-10">
              <div className="flex items-baseline space-x-4">
                {nav.map((item) => (
                  <Link
                    key={item.href}
                    href={item.href}
                    className="text-gray-500 hover:text-blue-600 px-3 py-2 rounded-md text-sm font-medium"
                  >
                    {item.label}
                  </Link>
                ))}
              </div>
            </div>
          </div>

          <div className="flex items-center space-x-4">
            {children ? (
              <>{children}</>
            ) : (
              <>
                <Link
                  href="/booking"
                  className="text-gray-500 hover:text-blue-600 px-3 py-2 rounded-md text-sm font-medium"
                >
                  Book a Tour
                </Link>
                <Link
                  href="/login"
                  className="text-gray-500 hover:text-blue-600 px-3 py-2 rounded-md text-sm font-medium"
                >
                  Sign In
                </Link>
                <Link
                  href="/register"
                  className="bg-blue-600 text-white hover:bg-blue-700 px-3 py-2 rounded-md text-sm font-medium"
                >
                  Sign Up
                </Link>
              </>
            )}
          </div>
        </div>
      </nav>
    </header>
  );
}