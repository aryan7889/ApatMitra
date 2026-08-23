'use client';
import { createContext, useContext, useEffect, useState } from 'react';

const EmergencyContext = createContext<any>(null);

export function EmergencyProvider({ children }: { children: React.ReactNode }) {
  const [emergencies, setEmergencies] = useState<any[]>([]);
  const [connectionStatus, setConnectionStatus] = useState('connecting');
  const [forms, setForms] = useState<Record<string, any>>({});
  const [activeTab, setActiveTab] = useState('Dashboard');

  useEffect(() => {
    const eventSource = new EventSource('/api/events');
    
    eventSource.onopen = () => setConnectionStatus('connected');
    eventSource.onerror = () => setConnectionStatus('error');
    
    eventSource.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);
        if (data.eventType === 'SOS_BROADCAST') {
          setEmergencies(prev => {
            const exists = prev.find(e => e.payload.requestId === data.payload.requestId);
            if (exists) return prev.map(e => e.payload.requestId === data.payload.requestId ? data : e);
            return [data, ...prev];
          });
        }
        if (data.eventType === 'SOS_CANCEL') {
            setEmergencies(prev => prev.filter(e => e.payload.requestId !== data.payload.requestId));
        }
        if (data.eventType === 'DRIVER_ACCEPT') {
            setEmergencies(prev => prev.map(e => {
                if (e.payload.requestId === data.payload.requestId) {
                    return { ...e, payload: { ...e.payload, assignedAmbulanceId: data.payload.ambulanceNo, driverName: data.payload.driverName, driverPhone: data.payload.driverPhone, etaMinutes: data.payload.etaMinutes } };
                }
                return e;
            }));
        }
        if (data.eventType === 'HOSPITAL_FORM_SUBMITTED') {
            setForms(prev => ({ ...prev, [data.payload.requestId]: { ...prev[data.payload.requestId], ...data.payload.formData } }));
        }
        if (data.eventType === 'ANGEL_ASSISTANCE') {
            setForms(prev => {
                const current = prev[data.payload.requestId] || {};
                return {
                    ...prev,
                    [data.payload.requestId]: {
                        ...current,
                        angelData: data.payload
                    }
                };
            });
        }
      } catch (e) {}
    };

    return () => eventSource.close();
  }, []);

  return (
    <EmergencyContext.Provider value={{ emergencies, connectionStatus, forms, activeTab, setActiveTab }}>
      {children}
    </EmergencyContext.Provider>
  );
}

export function useEmergency() {
  return useContext(EmergencyContext);
}
