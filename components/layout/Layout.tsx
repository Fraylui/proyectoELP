'use client'

import { ReactNode } from 'react'
import Header from './Header'
import Sidebar, { MenuSection } from './Sidebar'
import ErrorBoundary from '../ErrorBoundary'

interface LayoutProps {
  children: ReactNode
  menuItems: MenuSection[]
}

export default function Layout({ children, menuItems }: LayoutProps) {
  return (
    <ErrorBoundary>
      <div className="flex min-h-screen bg-gradient-to-br from-gray-50 via-blue-50/30 to-purple-50/20">
        <Sidebar menuItems={menuItems} />
        <div className="flex-1 flex flex-col lg:ml-0">
          <Header />
          <main className="flex-1 p-4 sm:p-6 lg:p-8">
            {children}
          </main>
        </div>
      </div>
    </ErrorBoundary>
  )
}

