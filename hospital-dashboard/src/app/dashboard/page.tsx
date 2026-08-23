'use client';
import { useEffect, useState } from 'react';
import { 
  AlertCircle, Clock, MapPin, Ambulance, Phone, Activity, 
  User, ClipboardList, Timer, Shield, FileCheck, PhoneCall, HeartPulse, UserRound, Map, CheckCircle
} from 'lucide-react';

import { useEmergency } from './context';

export default function DashboardPage() {
  const { emergencies, connectionStatus, forms, activeTab } = useEmergency();

  const currentEmergency = emergencies[0];
  const currentForm = currentEmergency ? forms[currentEmergency.payload.requestId] : null;

  if (activeTab === 'Registration') {
    return (
      <div className="space-y-6 max-w-[1200px] mx-auto">
        <h2 className="text-xl font-bold text-slate-900">Patient Registration & Pre-Arrival Triage</h2>
        
        {!currentForm?.patientName ? (
          <div className="bg-white rounded-xl border border-slate-200 p-16 text-center shadow-sm">
            <ClipboardList className="h-12 w-12 text-slate-300 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-slate-900">Waiting for Registration Form</h3>
            <p className="text-slate-500 mt-2">The patient or driver has not submitted the Pre-Arrival form yet.</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
            <div className="bg-emerald-50 px-6 py-4 border-b border-emerald-100 flex items-center gap-3">
              <CheckCircle className="h-6 w-6 text-emerald-600" />
              <div>
                <h3 className="font-bold text-emerald-800">Form Received</h3>
                <p className="text-xs text-emerald-600">Submitted at {currentForm.submittedAt || 'Just now'}</p>
              </div>
            </div>
            <div className="p-6 grid grid-cols-2 gap-8">
              <div>
                <h4 className="text-sm font-bold text-slate-900 uppercase tracking-wider mb-4 pb-2 border-b">Patient Details</h4>
                <div className="space-y-4">
                  <div>
                    <label className="text-xs text-slate-500 font-semibold">Full Name</label>
                    <div className="text-sm font-medium">{currentForm.patientName}</div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="text-xs text-slate-500 font-semibold">Age</label>
                      <div className="text-sm font-medium">{currentForm.age} yrs</div>
                    </div>
                    <div>
                      <label className="text-xs text-slate-500 font-semibold">Gender</label>
                      <div className="text-sm font-medium">{currentForm.gender}</div>
                    </div>
                  </div>
                  <div>
                    <label className="text-xs text-slate-500 font-semibold">Blood Group</label>
                    <div className="text-sm font-bold text-red-600">{currentForm.bloodGroup}</div>
                  </div>
                </div>
              </div>
              
              <div>
                <h4 className="text-sm font-bold text-slate-900 uppercase tracking-wider mb-4 pb-2 border-b">Triage & Vitals</h4>
                <div className="space-y-4">
                  <div>
                    <label className="text-xs text-slate-500 font-semibold">Primary Complaint</label>
                    <div className="text-sm font-medium">{currentForm.primaryComplaint}</div>
                  </div>
                  <div>
                    <label className="text-xs text-slate-500 font-semibold">Pain Scale (1-10)</label>
                    <div className="flex items-center gap-2">
                      <div className="h-2 flex-1 bg-slate-100 rounded-full overflow-hidden">
                        <div className="h-full bg-red-500" style={{ width: `${((currentForm.painScale || 0) / 10) * 100}%` }}></div>
                      </div>
                      <span className="text-sm font-bold text-red-600">{(currentForm.painScale || 0)}/10</span>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="bg-slate-50 p-3 rounded border border-slate-100">
                      <label className="text-[10px] text-slate-500 uppercase font-bold">Heart Rate</label>
                      <div className="text-lg font-bold text-slate-900">{currentForm.vitals?.heartRate} <span className="text-xs font-normal">bpm</span></div>
                    </div>
                    <div className="bg-slate-50 p-3 rounded border border-slate-100">
                      <label className="text-[10px] text-slate-500 uppercase font-bold">BP</label>
                      <div className="text-lg font-bold text-slate-900">{currentForm.vitals?.bloodPressure}</div>
                    </div>
                    <div className="bg-slate-50 p-3 rounded border border-slate-100">
                      <label className="text-[10px] text-slate-500 uppercase font-bold">SpO2</label>
                      <div className="text-lg font-bold text-slate-900">{currentForm.vitals?.spO2}%</div>
                    </div>
                    <div className="bg-slate-50 p-3 rounded border border-slate-100">
                      <label className="text-[10px] text-slate-500 uppercase font-bold">Temp</label>
                      <div className="text-lg font-bold text-slate-900">{currentForm.vitals?.temperature}°F</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <div className="px-6 py-4 bg-slate-50 border-t border-slate-200 flex justify-between items-center">
                {currentForm.angelData ? (
                  <div className="flex items-center gap-2 text-sm text-purple-700 bg-purple-100 px-3 py-1.5 rounded-lg border border-purple-200">
                    <UserRound className="h-4 w-4" />
                    <span className="font-bold">Angel Update:</span> {currentForm.angelData.status} - {currentForm.angelData.assistanceNotes}
                  </div>
                ) : (
                  <div className="text-sm text-slate-500 italic">Waiting for Angel updates...</div>
                )}
                <button className="px-6 py-2 bg-blue-600 text-white font-bold rounded-lg shadow-sm">Sync to ER System</button>
            </div>
          </div>
        )}
      </div>
    );
  }

  if (activeTab === 'Insurance') {
    return (
      <div className="space-y-6 max-w-[1200px] mx-auto">
        <h2 className="text-xl font-bold text-slate-900">Insurance & Cashless Pre-Auth</h2>
        {!currentForm?.patientName ? (
          <div className="bg-white rounded-xl border border-slate-200 p-16 text-center shadow-sm">
            <Shield className="h-12 w-12 text-slate-300 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-slate-900">Waiting for Insurance Data</h3>
            <p className="text-slate-500 mt-2">The patient has not submitted their insurance details yet.</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
            <div className="bg-blue-50 px-6 py-4 border-b border-blue-100 flex items-center justify-between">
              <div className="flex items-center gap-3">
                <Shield className="h-6 w-6 text-blue-600" />
                <div>
                  <h3 className="font-bold text-blue-800">Insurance Received</h3>
                  <p className="text-xs text-blue-600">ID: {(currentForm.selectedInsuranceId || "Unknown")}</p>
                </div>
              </div>
              <span className="px-3 py-1 bg-amber-100 text-amber-700 text-xs font-bold rounded-full border border-amber-200">
                Verification Pending
              </span>
            </div>
            <div className="p-6">
                <p className="text-sm text-slate-600">The patient has selected an insurance provider for cashless admission. You can now initiate the pre-authorization request with the TPA before the patient arrives.</p>
                
                {currentForm.angelData && (
                  <div className="mt-4 p-4 bg-purple-50 border border-purple-100 rounded-lg flex gap-3">
                    <UserRound className="h-5 w-5 text-purple-600 shrink-0" />
                    <div>
                      <h4 className="text-sm font-bold text-purple-900">Angel Guardian Note</h4>
                      <p className="text-sm text-purple-700 mt-1">{currentForm.angelData.assistanceNotes}</p>
                    </div>
                  </div>
                )}

                <div className="mt-8 border border-slate-200 rounded-lg p-6 bg-slate-50">
                    <h4 className="font-bold text-slate-800 mb-4">Action Required</h4>
                    <button className="px-4 py-2 bg-slate-900 text-white text-sm font-bold rounded shadow hover:bg-slate-800">
                        Initiate TPA Pre-Auth
                    </button>
                </div>
            </div>
          </div>
        )}
      </div>
    )
  }

  return (
    <div className="space-y-6 max-w-[1600px] mx-auto">
      <div className="flex items-center justify-between mb-2">
        <h2 className="text-xl font-bold text-slate-900">Hospital Command Center</h2>
        <div className="flex items-center gap-2 text-sm font-medium">
          <span className="text-slate-500">Live Sync:</span>
          {connectionStatus === 'connected' ? (
            <span className="text-emerald-600 flex items-center gap-1"><span className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse"></span> Connected</span>
          ) : connectionStatus === 'connecting' ? (
            <span className="text-amber-600 flex items-center gap-1"><Activity className="h-3 w-3 animate-spin" /> Connecting...</span>
          ) : (
            <span className="text-red-600">Disconnected</span>
          )}
        </div>
      </div>

      {/* Top Metrics Row */}
      <div className="grid grid-cols-4 gap-6">
        <div className="bg-white rounded-xl border-l-4 border-l-red-500 border border-slate-200 p-5 shadow-sm flex items-center justify-between">
          <div>
            <h3 className="text-sm font-semibold text-slate-500 mb-1">Incoming Emergencies</h3>
            <div className="text-3xl font-bold text-slate-900">{emergencies.length}</div>
            <div className="text-xs text-red-500 font-medium mt-1">Needs Response</div>
          </div>
          <div className="h-12 w-12 rounded-full bg-red-50 flex items-center justify-center">
            <AlertCircle className="h-6 w-6 text-red-500" />
          </div>
        </div>
        
        <div className="bg-white rounded-xl border-t-4 border-t-blue-500 border border-slate-200 p-5 shadow-sm flex items-center justify-between">
          <div>
            <h3 className="text-sm font-semibold text-slate-500 mb-1">Active Patients</h3>
            <div className="text-3xl font-bold text-slate-900">3</div>
            <div className="text-xs text-slate-500 font-medium mt-1">Under Treatment</div>
          </div>
          <div className="h-12 w-12 rounded-full bg-blue-50 flex items-center justify-center">
            <User className="h-6 w-6 text-blue-500" />
          </div>
        </div>
        
        <div className="bg-white rounded-xl border-t-4 border-t-emerald-500 border border-slate-200 p-5 shadow-sm flex items-center justify-between">
          <div>
            <h3 className="text-sm font-semibold text-slate-500 mb-1">Today's Admissions</h3>
            <div className="text-3xl font-bold text-slate-900">8</div>
            <div className="text-xs text-slate-500 font-medium mt-1">Total Admissions</div>
          </div>
          <div className="h-12 w-12 rounded-full bg-emerald-50 flex items-center justify-center">
            <ClipboardList className="h-6 w-6 text-emerald-500" />
          </div>
        </div>
        
        <div className="bg-white rounded-xl border-t-4 border-t-amber-500 border border-slate-200 p-5 shadow-sm flex items-center justify-between">
          <div>
            <h3 className="text-sm font-semibold text-slate-500 mb-1">Avg. Response Time</h3>
            <div className="text-3xl font-bold text-slate-900">4m 32s</div>
            <div className="text-xs text-slate-500 font-medium mt-1">This Month</div>
          </div>
          <div className="h-12 w-12 rounded-full bg-amber-50 flex items-center justify-center">
            <Timer className="h-6 w-6 text-amber-500" />
          </div>
        </div>
      </div>

      {currentEmergency ? (
        <>
          {/* Main Content Grid */}
          <div className="grid grid-cols-12 gap-6">
            {/* Left Column: Emergency Card */}
            <div className="col-span-3 bg-white rounded-xl border border-red-200 shadow-sm overflow-hidden flex flex-col">
              <div className="bg-red-50 border-b border-red-100 px-5 py-3 flex items-center justify-between">
                <div className="flex items-center gap-2 text-red-600 font-bold text-xs uppercase tracking-wider">
                  <AlertCircle className="h-4 w-4" /> Incoming Emergency
                </div>
                <div className="text-xs text-slate-500 font-medium">0 mins ago</div>
              </div>
              
              <div className="p-5 flex-1 flex flex-col">
                <div className="flex justify-between items-start mb-1">
                  <h2 className="text-2xl font-bold text-slate-900">{currentEmergency.payload.patientName}</h2>
                  <span className="bg-red-100 text-red-700 text-xs font-bold px-2 py-1 rounded border border-red-200">
                    CRITICAL
                  </span>
                </div>
                <div className="text-sm text-slate-600 font-medium mb-6">
                  {currentEmergency.payload.patientAge} yrs • {currentEmergency.payload.patientGender} • {currentEmergency.payload.bloodGroup}
                </div>

                <div className="space-y-4 flex-1">
                  <div className="flex items-start gap-3">
                    <HeartPulse className="h-5 w-5 text-slate-400 mt-0.5" />
                    <div>
                      <div className="text-xs text-slate-500 font-semibold uppercase">Emergency Type</div>
                      <div className="text-sm font-medium text-slate-900">{currentEmergency.payload.severity || 'Medical Emergency'}</div>
                    </div>
                  </div>
                  
                  <div className="flex items-start gap-3">
                    <MapPin className="h-5 w-5 text-slate-400 mt-0.5" />
                    <div>
                      <div className="text-xs text-slate-500 font-semibold uppercase">Pickup Location</div>
                      <div className="text-sm font-medium text-slate-900">{currentEmergency.payload.pickupAddress}</div>
                    </div>
                  </div>

                  <div className="grid grid-cols-3 gap-4 pt-4 border-t border-slate-100 mt-4">
                    <div>
                      <div className="text-xs text-slate-500 font-semibold mb-1">Ambulance</div>
                      <div className="text-sm font-bold text-blue-600">{currentEmergency.payload.assignedAmbulanceId || 'Searching...'}</div>
                    </div>
                    <div>
                      <div className="text-xs text-slate-500 font-semibold mb-1">ETA</div>
                      <div className="text-sm font-bold text-slate-900">{currentEmergency.payload.etaMinutes ? `${currentEmergency.payload.etaMinutes} min` : '-'}</div>
                    </div>
                    <div>
                      <div className="text-xs text-slate-500 font-semibold mb-1">Distance</div>
                      <div className="text-sm font-bold text-slate-900">{currentEmergency.payload.hospitalDistanceKm ? `${currentEmergency.payload.hospitalDistanceKm} km` : '-'}</div>
                    </div>
                  </div>
                </div>

                <div className="grid grid-cols-2 gap-3 mt-6 pt-4 border-t border-slate-100">
                  <button className="px-4 py-2.5 text-sm font-bold text-slate-700 bg-white border border-slate-300 rounded-lg hover:bg-slate-50 shadow-sm">
                    Unavailable
                  </button>
                  <button 
                    onClick={async () => {
                        await fetch('/api/hospital/accept', {
                            method: 'POST',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify({
                                requestId: currentEmergency.payload.requestId,
                                hospitalId: currentEmergency.payload.hospitalId
                            })
                        });
                        alert('Accepted! Broadcasting HOSPITAL_ACCEPTED to Android Apps.');
                    }}
                    className="px-4 py-2.5 text-sm font-bold text-white bg-red-600 border border-transparent rounded-lg hover:bg-red-700 shadow-sm flex items-center justify-center gap-2">
                    Accept Patient
                  </button>
                </div>
              </div>
            </div>

            {/* Middle Column: Patient Summary */}
            <div className="col-span-5 bg-white rounded-xl border border-slate-200 shadow-sm p-6">
              <div className="flex items-center justify-between mb-6">
                <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider">Pre-Arrival Information</h3>
                <span className="text-xs text-slate-500">Last updated: Just now</span>
              </div>
              
              {/* Progress Bars */}
              <div className="flex justify-between items-end mb-2 px-2">
                <div className="text-center">
                  <div className="text-xs font-semibold text-slate-600 mb-1">Registration</div>
                  <div className="text-lg font-bold text-emerald-500">80%</div>
                </div>
                <div className="text-center">
                  <div className="text-xs font-semibold text-slate-600 mb-1">Insurance</div>
                  <div className="text-lg font-bold text-amber-500">60%</div>
                </div>
                <div className="text-center">
                  <div className="text-xs font-semibold text-slate-600 mb-1">Documents</div>
                  <div className="text-lg font-bold text-red-500">40%</div>
                </div>
                <div className="text-center">
                  <div className="text-xs font-semibold text-slate-600 mb-1">Overall</div>
                  <div className="text-lg font-bold text-blue-500">64%</div>
                </div>
              </div>
              
              <div className="h-2 w-full bg-slate-100 rounded-full mb-8 flex overflow-hidden">
                <div className="h-full bg-emerald-500 w-[40%] border-r-2 border-white"></div>
                <div className="h-full bg-amber-500 w-[15%] border-r-2 border-white"></div>
                <div className="h-full bg-red-500 w-[9%] border-r-2 border-white"></div>
              </div>

              <h4 className="text-sm font-bold text-slate-800 mb-4 pb-2 border-b border-slate-100">Patient Summary</h4>
              <div className="grid grid-cols-2 gap-y-6 gap-x-4">
                <div className="flex items-start gap-3">
                  <UserRound className="h-4 w-4 text-blue-500 mt-1" />
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-0.5">Age / Gender</div>
                    <div className="text-sm font-medium text-slate-900">{currentEmergency.payload.patientAge} yrs / {currentEmergency.payload.patientGender}</div>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <PhoneCall className="h-4 w-4 text-blue-500 mt-1" />
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-0.5">Emergency Contact</div>
                    <div className="text-sm font-medium text-slate-900">Angel (Wife)<br/>+91 98765 43211</div>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <Activity className="h-4 w-4 text-red-500 mt-1" />
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-0.5">Blood Group</div>
                    <div className="text-sm font-medium text-slate-900">{currentEmergency.payload.bloodGroup}</div>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <AlertCircle className="h-4 w-4 text-red-500 mt-1" />
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-0.5">Allergies</div>
                    <div className="text-sm font-medium text-slate-900">{currentEmergency.payload.allergies || 'No known allergies'}</div>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <Phone className="h-4 w-4 text-slate-400 mt-1" />
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-0.5">Mobile</div>
                    <div className="text-sm font-medium text-slate-900">{currentEmergency.payload.patientPhone}</div>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <Shield className="h-4 w-4 text-slate-400 mt-1" />
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-0.5">Known Conditions</div>
                    <div className="text-sm font-medium text-slate-900">{currentEmergency.payload.chronicConditions || 'Hypertension'}</div>
                  </div>
                </div>
              </div>
            </div>

            {/* Right Column: Map & Tracking */}
            <div className="col-span-4 bg-white rounded-xl border border-slate-200 shadow-sm flex flex-col overflow-hidden">
              <div className="p-4 border-b border-slate-100 flex items-center justify-between">
                <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider">Live Ambulance Tracking</h3>
                <div className="flex items-center gap-1.5 px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 text-xs font-bold">
                  <span className="h-1.5 w-1.5 rounded-full bg-emerald-500 animate-pulse"></span> Live
                </div>
              </div>
              <div className="flex-1 bg-slate-100 relative min-h-[200px] flex items-center justify-center">
                <Map className="h-12 w-12 text-slate-300" />
                <div className="absolute inset-0 bg-blue-50/50 flex flex-col items-center justify-center text-slate-500 text-sm font-medium">
                  Map visualization active
                </div>
              </div>
              <div className="p-4 bg-white">
                <div className="grid grid-cols-3 gap-4">
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-1">Ambulance</div>
                    <div className="text-sm font-bold text-slate-900">{currentEmergency.payload.assignedAmbulanceId || 'Waiting...'}</div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-1">Driver</div>
                    <div className="text-sm font-bold text-slate-900 truncate">{currentEmergency.payload.driverName || '-'}</div>
                  </div>
                  <div>
                    <div className="text-xs text-slate-500 font-semibold mb-1">Status</div>
                    <div className="text-sm font-bold text-blue-600">{currentEmergency.payload.assignedAmbulanceId ? 'En Route' : 'Searching'}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {/* Bottom Row */}
          <div className="grid grid-cols-4 gap-6">
            <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-5">
              <div className="flex justify-between items-center mb-4">
                <h3 className="text-xs font-bold text-slate-800 uppercase tracking-wider">Registration Details</h3>
                <span className="text-xs font-bold text-amber-600 bg-amber-50 px-2 py-0.5 rounded">80% Complete</span>
              </div>
              <div className="space-y-3">
                <div className="flex justify-between text-sm">
                  <span className="text-slate-600 flex items-center gap-2"><CheckCircle className="h-4 w-4 text-emerald-500"/> Patient Details</span>
                  <span className="text-emerald-600 font-medium">Complete</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-600 flex items-center gap-2"><CheckCircle className="h-4 w-4 text-emerald-500"/> Emergency Details</span>
                  <span className="text-emerald-600 font-medium">Complete</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-600 flex items-center gap-2"><CheckCircle className="h-4 w-4 text-emerald-500"/> Medical History</span>
                  <span className="text-emerald-600 font-medium">Complete</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-600 flex items-center gap-2"><Clock className="h-4 w-4 text-amber-500"/> ID Proof</span>
                  <span className="text-amber-600 font-medium">Pending</span>
                </div>
              </div>
            </div>
            
            <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-5">
              <div className="flex justify-between items-center mb-4">
                <h3 className="text-xs font-bold text-slate-800 uppercase tracking-wider">Insurance Details</h3>
                <span className="text-xs font-bold text-amber-600 bg-amber-50 px-2 py-0.5 rounded">60% Complete</span>
              </div>
              <div className="space-y-3">
                <div className="flex justify-between text-sm">
                  <span className="text-slate-500">Provider</span>
                  <span className="text-slate-900 font-medium">Star Health</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-500">Policy Number</span>
                  <span className="text-slate-900 font-medium">SH-1234-5678</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-500">Status</span>
                  <span className="text-amber-600 font-medium">Verification Pending</span>
                </div>
                <div className="flex justify-between text-sm pt-2 border-t border-slate-100">
                  <span className="text-slate-500">Insurance Card</span>
                  <span className="text-red-600 font-medium">Missing Upload</span>
                </div>
              </div>
            </div>

            <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-5">
              <div className="flex justify-between items-center mb-4">
                <h3 className="text-xs font-bold text-slate-800 uppercase tracking-wider">Documents</h3>
                <span className="text-xs font-bold text-red-600 bg-red-50 px-2 py-0.5 rounded">40% Complete</span>
              </div>
              <div className="space-y-3">
                <div className="flex justify-between text-sm">
                  <span className="text-slate-600 flex items-center gap-2"><CheckCircle className="h-4 w-4 text-emerald-500"/> ID Proof</span>
                  <span className="text-emerald-600 font-medium">Uploaded</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-600 flex items-center gap-2"><Clock className="h-4 w-4 text-amber-500"/> Insurance Card</span>
                  <span className="text-amber-600 font-medium">Pending</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-slate-600 flex items-center gap-2"><Clock className="h-4 w-4 text-amber-500"/> Medical Reports</span>
                  <span className="text-amber-600 font-medium">Pending</span>
                </div>
              </div>
            </div>
            
            <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-5">
              <div className="flex justify-between items-center mb-4">
                <h3 className="text-xs font-bold text-slate-800 uppercase tracking-wider">Emergency Timeline</h3>
              </div>
              <div className="relative border-l border-slate-200 ml-3 space-y-4">
                <div className="relative pl-6">
                  <div className="absolute -left-1.5 top-1.5 h-3 w-3 rounded-full bg-emerald-500 ring-4 ring-white"></div>
                  <div className="text-sm font-medium text-slate-900">SOS Triggered</div>
                  <div className="text-xs text-slate-500">Just now</div>
                </div>
                <div className="relative pl-6">
                  <div className="absolute -left-1.5 top-1.5 h-3 w-3 rounded-full bg-blue-500 ring-4 ring-white"></div>
                  <div className="text-sm font-medium text-slate-900">Searching Ambulance</div>
                  <div className="text-xs text-slate-500">In progress...</div>
                </div>
                <div className="relative pl-6">
                  <div className="absolute -left-1.5 top-1.5 h-3 w-3 rounded-full bg-slate-200 ring-4 ring-white"></div>
                  <div className="text-sm font-medium text-slate-400">Ambulance Assigned</div>
                </div>
              </div>
            </div>
          </div>
        </>
      ) : (
        <div className="bg-white rounded-xl border border-dashed border-slate-300 p-16 text-center mt-6">
          <div className="mx-auto h-16 w-16 text-slate-300 mb-4 flex items-center justify-center">
            <Activity className="h-10 w-10" />
          </div>
          <h3 className="text-lg font-bold text-slate-900">No active emergencies</h3>
          <p className="mt-1 text-sm text-slate-500">Waiting for incoming SOS requests...</p>
        </div>
      )}
    </div>
  );
}
