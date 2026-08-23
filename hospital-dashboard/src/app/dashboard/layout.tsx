'use client';
import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { 
  Building2, LogOut, Activity, LayoutDashboard, AlertTriangle, 
  Clock, CheckCircle, History, FileText, Shield, FileCheck, 
  Stethoscope, Settings, Users, Bell, ChevronDown, PieChart, Download
} from 'lucide-react';

import { EmergencyProvider, useEmergency } from './context';

export default function DashboardLayout({ children }: { children: React.ReactNode }) {
  return (
    <EmergencyProvider>
      <DashboardLayoutInner>{children}</DashboardLayoutInner>
    </EmergencyProvider>
  )
}

function DashboardLayoutInner({ children }: { children: React.ReactNode }) {
  const [hospital, setHospital] = useState<any>(null);
  const router = useRouter();
  const { activeTab, setActiveTab } = useEmergency();

  useEffect(() => {
    fetch('/api/auth/me')
      .then(res => {
        if (!res.ok) throw new Error('Unauthorized');
        return res.json();
      })
      .then(data => setHospital(data.hospital))
      .catch(() => router.push('/login'));
  }, [router]);

  if (!hospital) {
    return <div className="min-h-screen flex items-center justify-center bg-slate-50"><Activity className="animate-spin text-red-600 h-8 w-8" /></div>;
  }

  const handleLogout = () => {
    document.cookie = 'hospitalId=; path=/; expires=Thu, 01 Jan 1970 00:00:01 GMT';
    router.push('/login');
  };

  const NavGroup = ({ title }: { title: string }) => (
    <div className="px-6 mt-6 mb-2 text-xs font-semibold text-slate-400 tracking-wider uppercase">
      {title}
    </div>
  );

  const NavItem = ({ icon: Icon, label, badge = 0 }: { icon: any, label: string, badge?: number }) => {
    const active = activeTab === label;
    return (
      <button onClick={() => setActiveTab(label)} className={`w-full flex items-center justify-between px-6 py-2.5 mx-2 rounded-lg transition-colors ${active ? 'bg-blue-600/10 text-blue-500' : 'text-slate-300 hover:bg-slate-800 hover:text-white'}`}>
        <div className="flex items-center gap-3">
          <Icon className="h-5 w-5" />
          <span className="text-sm font-medium">{label}</span>
        </div>
        {badge > 0 && (
          <span className="bg-red-600 text-white text-[10px] font-bold px-2 py-0.5 rounded-full">
            {badge}
          </span>
        )}
      </button>
    );
  };

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-[#0f172a] text-slate-300 flex flex-col h-screen sticky top-0">
        <div className="h-16 flex items-center px-6 border-b border-slate-800 mb-4 bg-slate-900">
          <div className="flex items-center gap-3">
            <div className="h-8 w-8 bg-red-600 rounded flex items-center justify-center shadow-lg shadow-red-600/20">
              <Building2 className="h-5 w-5 text-white" />
            </div>
            <div>
              <h1 className="text-lg font-bold text-white leading-none">AapatMitra</h1>
              <span className="text-[10px] text-slate-400 font-medium uppercase tracking-wider">Hospital Dashboard</span>
            </div>
          </div>
        </div>
        
        <div className="flex-1 overflow-y-auto pb-6">
          <NavItem icon={LayoutDashboard} label="Dashboard" />
          
          <NavGroup title="Emergencies" />
          <NavItem icon={AlertTriangle} label="Incoming" badge={1} />
          <NavItem icon={Clock} label="Active" badge={3} />
          <NavItem icon={CheckCircle} label="Accepted" />
          <NavItem icon={History} label="History" />
          
          <NavGroup title="Patient Management" />
          <NavItem icon={FileText} label="Registration" />
          <NavItem icon={Shield} label="Insurance" />
          <NavItem icon={FileCheck} label="Documents" />
          <NavItem icon={Stethoscope} label="Medical Info" />
          
          <NavGroup title="Hospital Operations" />
          <NavItem icon={Settings} label="Readiness" />
          <NavItem icon={Building2} label="Capacity" />
          <NavItem icon={Users} label="Staff" />
          
          <NavGroup title="Reports" />
          <NavItem icon={PieChart} label="Analytics" />
          <NavItem icon={Download} label="Download Reports" />
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col h-screen overflow-hidden">
        {/* Topbar */}
        <header className="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-6 shrink-0">
          <div className="flex items-center gap-2">
            <span className="font-semibold text-slate-900">{hospital?.name}</span>
            <ChevronDown className="h-4 w-4 text-slate-400" />
            <div className="ml-2 px-2 py-1 rounded-full bg-emerald-50 border border-emerald-100 flex items-center gap-1.5">
              <span className="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
              <span className="text-xs font-semibold text-emerald-700">Active</span>
            </div>
          </div>
          
          <div className="flex items-center gap-6">
            <div className="flex flex-col items-end">
              <span className="text-[10px] text-slate-500 uppercase font-semibold">Emergency Dept.</span>
              <span className="text-xs font-bold text-emerald-600">Available</span>
            </div>
            <div className="h-8 w-px bg-slate-200"></div>
            <div className="flex flex-col items-end">
              <span className="text-[10px] text-slate-500 uppercase font-semibold">ICU Beds</span>
              <span className="text-xs font-bold text-emerald-600">12 / 30</span>
            </div>
            <div className="h-8 w-px bg-slate-200"></div>
            <button className="relative p-2 text-slate-400 hover:text-slate-600">
              <Bell className="h-5 w-5" />
              <span className="absolute top-1 right-1 h-2 w-2 rounded-full bg-red-600 border border-white"></span>
            </button>
            <div className="flex items-center gap-3 pl-4 border-l border-slate-200">
              <div className="text-right hidden sm:block">
                <div className="text-sm font-bold text-slate-900">Dr. R. Sharma</div>
                <div className="text-xs text-slate-500">Admin</div>
              </div>
              <button onClick={handleLogout} className="h-8 w-8 rounded-full bg-slate-100 flex items-center justify-center text-slate-500 hover:bg-slate-200 transition-colors">
                <LogOut className="h-4 w-4" />
              </button>
            </div>
          </div>
        </header>

        {/* Dashboard Content */}
        <main className="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
          {children}
        </main>
      </div>
    </div>
  );
}
