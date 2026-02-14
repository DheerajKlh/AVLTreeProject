import React, { useState } from 'react';
import Tree from 'react-d3-tree';
import axios from 'axios';
import './App.css';

// Center the tree
const translate = { x: window.innerWidth / 2, y: 100 };

export default function App() {
  const [treeData, setTreeData] = useState(null);
  const [inputValue, setInputValue] = useState('');
  const [statusMsg, setStatusMsg] = useState('SYSTEM READY');
  const [statusType, setStatusType] = useState('normal'); // 'normal', 'success', 'error'
  
  // Speed State: 1 (Slow) to 100 (Fast)
  const [speedVal, setSpeedVal] = useState(50); 
  
  // Helper to convert Speed (1-100) to Delay (ms)
  // Speed 100 -> 200ms delay
  // Speed 1   -> 2000ms delay
  const getDelay = () => {
    return 2200 - (speedVal * 20);
  };

  // --- API CALLS ---
  const handleInsert = async () => {
    if (!inputValue) return;
    setStatusMsg(`PROCESSING INSERT: ${inputValue}...`);
    setStatusType('normal');
    
    try {
      const response = await axios.get(`http://localhost:8080/api/avl/insert/${inputValue}`);
      
      if (Array.isArray(response.data)) {
        const steps = response.data;
        for (let i = 0; i < steps.length; i++) {
          setTreeData(steps[i]);
          
          if (i < steps.length - 1) {
             setStatusMsg(`⚠ UNBALANCED DETECTED`);
             setStatusType('error');
             // Wait based on calculated delay
             await new Promise(r => setTimeout(r, getDelay()));
          } else {
             setStatusMsg(`✅ BALANCED & INSERTED`);
             setStatusType('success');
          }
        }
      } else {
        setTreeData(response.data);
        setStatusMsg(`✅ INSERTED [${inputValue}]`);
        setStatusType('success');
      }
      setInputValue('');
    } catch (error) { 
        console.error(error);
        setStatusMsg("❌ CONNECTION ERROR");
        setStatusType('error');
    }
  };

  const handleDelete = async () => {
    if (!inputValue) return;
    setStatusMsg(`REMOVING NODE: ${inputValue}...`);
    try {
      const response = await axios.get(`http://localhost:8080/api/avl/delete/${inputValue}`);
      setTreeData(response.data);
      setInputValue('');
      setStatusMsg(`🗑 DELETED [${inputValue}]`);
      setStatusType('success');
    } catch (error) { console.error(error); }
  };

  const handleSearch = async () => {
    if (!inputValue || !treeData) return;
    try {
      const response = await axios.get(`http://localhost:8080/api/avl/search/${inputValue}`);
      const path = response.data;
      if (path.length === 0) { setStatusMsg("⚠️ NODE NOT FOUND"); setStatusType('error'); return; }

      setStatusMsg(`🔍 SEARCHING...`);
      await animatePath(path);
    } catch (error) { console.error(error); }
  };

  const handleReset = async () => {
    await axios.get('http://localhost:8080/api/avl/reset');
    setTreeData(null);
    setStatusMsg('♻️ SYSTEM RESET');
    setStatusType('normal');
  };

  // --- ANIMATION LOGIC ---
  const animatePath = async (path) => {
    const stepDelay = getDelay() * 0.6; // Search moves slightly faster than insert
    const delay = (ms) => new Promise(res => setTimeout(res, ms));

    let currentTree = JSON.parse(JSON.stringify(treeData));
    resetColors(currentTree);
    setTreeData({...currentTree});
    
    for (let i = 0; i < path.length; i++) {
        const targetValue = path[i];
        updateNodeColor(currentTree, targetValue, '#f1c40f'); 
        setTreeData({...currentTree}); 
        
        await delay(stepDelay);
        
        const isLast = i === path.length - 1;
        const finalColor = (isLast && targetValue === inputValue) ? '#00ff88' : '#00d2ff'; 
        updateNodeColor(currentTree, targetValue, finalColor);
        setTreeData({...currentTree});
    }
    setStatusMsg(`🏁 FOUND AT DEPTH ${path.length}`);
    setStatusType('success');
  };

  // Helpers
  const updateNodeColor = (node, value, color) => {
    if (!node) return;
    if (node.name === value) node.attributes = { ...node.attributes, color: color };
    if (node.children) node.children.forEach(child => updateNodeColor(child, value, color));
  };

  const resetColors = (node) => {
      if (!node) return;
      if (node.attributes) delete node.attributes.color;
      if (node.children) node.children.forEach(resetColors);
  }

  // --- CUSTOM RENDERER ---
  const renderCustomNode = ({ nodeDatum, toggleNode }) => {
    const isUnbalanced = nodeDatum.attributes?.color === "#ff0000";
    
    return (
      <g>
        {isUnbalanced && (
          <circle r={35} fill="rgba(255, 50, 50, 0.3)">
            <animate attributeName="r" from="30" to="45" dur="1s" repeatCount="indefinite" />
            <animate attributeName="opacity" from="0.8" to="0" dur="1s" repeatCount="indefinite" />
          </circle>
        )}
        
        <circle r={24} fill="#1a1a2e" strokeWidth="0" /> {/* Background blocker for lines */}
        
        <circle 
          r={22} 
          fill={nodeDatum.attributes?.color || "#2c3e50"} 
          stroke={isUnbalanced ? "#ff4757" : (nodeDatum.attributes?.color ? "#fff" : "#00d2ff")} 
          strokeWidth={isUnbalanced ? "3" : "2"}
          onClick={toggleNode} 
          style={{ cursor: 'pointer', transition: `fill ${getDelay()}ms ease, stroke ${getDelay()}ms ease` }}
        />
        
        <text fill="white" strokeWidth="0" x="0" y="6" textAnchor="middle" style={{fontWeight: '600', fontSize: '14px', pointerEvents: 'none'}}>
          {nodeDatum.name}
        </text>
        
        {isUnbalanced && (
           <text fill="#ff4757" strokeWidth="0" x="0" y="-35" textAnchor="middle" fontSize="12" fontWeight="bold">
             UNBALANCED
           </text>
        )}
      </g>
    );
  };

  return (
    <div className="dashboard">
      <header className="top-bar">
        <h1>AVL VISUALIZER <span style={{color:'#00d2ff', fontSize:'0.5em'}}>v2.0</span></h1>
        
        {/* Status Pill */}
        <div className={`status-pill ${statusType}`}>
           {statusMsg}
        </div>
      </header>
      
      <div className="controls-container">
         <div className="input-group">
            <input 
              className="cyber-input"
              type="number" 
              value={inputValue}
              onChange={(e) => setInputValue(e.target.value)}
              placeholder="Enter Node..."
            />
            <button className="cyber-btn insert" onClick={handleInsert}>INSERT</button>
            <button className="cyber-btn search" onClick={handleSearch}>SEARCH</button>
            <button className="cyber-btn delete" onClick={handleDelete}>DELETE</button>
            <button className="cyber-btn reset"  onClick={handleReset}>RESET</button>
         </div>

         <div className="slider-group">
            <span className="slider-label">SPEED</span>
            <input 
                type="range" 
                min="1" 
                max="100" 
                value={speedVal} 
                onChange={(e) => setSpeedVal(Number(e.target.value))}
                className="cyber-slider"
            />
         </div>
      </div>

      <div className="tree-viewport">
        {treeData ? (
          <Tree 
            data={treeData} 
            translate={translate} 
            orientation="vertical" 
            pathFunc="step" 
            renderCustomNodeElement={renderCustomNode} 
            transitionDuration={getDelay() * 0.8} 
            zoomable={true}
            separation={{siblings: 1.5, nonSiblings: 2}}
          />
        ) : (
          <div className="empty-state">
            <div className="pulse-circle"></div>
            <p>WAITING FOR DATA INPUT</p>
          </div>
        )}
      </div>
    </div>
  );
}