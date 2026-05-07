import React, { useState, useEffect, useRef } from 'react';
import {
  getPrices,
  getTradeHistory,
  placeOrder,
  getPositions
} from './services/api';



function App() {
const [prices, setPrices] = useState({});
  const [prevPrices, setPrevPrices] = useState({});
  const [trades, setTrades] = useState([]);
  const [symbol, setSymbol] = useState('EURUSD');
  const [quantity, setQuantity] = useState(1);
  const [isConnected, setIsConnected] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [notification, setNotification] = useState(null);
  const [positions, setPositions] = useState([]);
const tradesPerPage = 10;
  
  // High aur Low prices track karne ke liye
  const [stats, setStats] = useState({}); 
  const indexOfLastTrade = currentPage * tradesPerPage;
const indexOfFirstTrade = indexOfLastTrade - tradesPerPage;
const currentTrades = trades.slice(indexOfFirstTrade, indexOfLastTrade);

const totalPages = Math.ceil(trades.length / tradesPerPage);

  // 1. Live Prices Fetch with High/Low Logic
 useEffect(() => {
  const interval = setInterval(() => {
    getPrices()
      .then(res => {
        setPrevPrices(prev => prices);   // 👈 old save करो
        setPrices(res.data);             // 👈 new set करो
        setIsConnected(true);
      })
      .catch(() => setIsConnected(false));
  }, 1000);

  return () => clearInterval(interval);
}, [prices]);
 const getPriceColor = (sym, currentPrice) => {
  const prev = prevPrices[sym]?.lastPrice;

  if (!prev) return "text-yellow-400";
  if (currentPrice > prev) return "text-green-400 animate-pulse";
  if (currentPrice < prev) return "text-red-400 animate-pulse";
  return "text-yellow-400";
};

  // 2. Initial Trade History
  useEffect(() => {
    getTradeHistory().then(res => setTrades(res.data));
  }, []);

  useEffect(() => {

  const loadPositions = () => {
    getPositions()
      .then(res => setPositions(res.data))
      .catch(err => console.log(err));
  };

  loadPositions();

  const interval = setInterval(loadPositions, 2000);

  return () => clearInterval(interval);

}, []);

  // 3. Handle Order submission without refresh[cite: 1]
  const handleTrade = (side) => {
  const order = { symbol, quantity, side };

  placeOrder(order)
    .then(res => {
      setTrades(prev => [res.data, ...prev]);
      getPositions()
  .then(res => setPositions(res.data));
      setCurrentPage(1);

      // ✅ Notification show karo
      setNotification({
        type: side === "Buy" ? "success" : "error",
        message: `${side} Order Executed @ ${res.data.price.toFixed(5)}`
      });

      // ✅ 3 sec baad auto hide
      setTimeout(() => setNotification(null), 3000);

    })
    .catch(() => {
      setNotification({
        type: "error",
        message: "Order Failed ❌"
      });

      setTimeout(() => setNotification(null), 3000);
    });
};

  const getPriceChange = (sym, current) => {
  const prev = prevPrices[sym]?.lastPrice;

  if (!prev || !current) return { color: "text-yellow-400", arrow: "", diff: "" };

  const diff = current - prev;

  if (diff > 0) {
    return {
      color: "text-green-400",
      arrow: "▲",
      diff: `+${diff.toFixed(5)}`
    };
  } else if (diff < 0) {
    return {
      color: "text-red-400",
      arrow: "▼",
      diff: `${diff.toFixed(5)}`
    };
  } else {
    return { color: "text-yellow-400", arrow: "", diff: "0.00000" };
  }
};

  return (
    
    <div className="min-h-screen bg-[#0b0e11] text-white p-4 md:p-6 font-sans">
      
     {notification && (
  <div className={`fixed top-5 left-1/2 transform -translate-x-1/2 z-50 
px-6 py-3 rounded-lg shadow-lg text-white font-semibold
transition-all duration-300 ease-in-out
${notification ? "opacity-100 translate-y-0" : "opacity-0 -translate-y-5"}
${notification.type === "success" ? "bg-green-600" : "bg-red-600"}`}>
    
    {notification.message}
  </div>
)}

      {/* Header with Connection Status[cite: 1] */}
      <header className="flex flex-wrap justify-between items-center mb-6 border-b border-gray-700 pb-4 gap-2">
        <h1 className="text-xl md:text-2xl font-bold text-yellow-500 uppercase tracking-wider">
          Mini Trading Platform
        </h1>
        <div className="flex items-center gap-2 bg-[#1e2329] px-3 py-1 rounded-full border border-gray-700">
  <span className={`w-2 h-2 rounded-full ${isConnected ? 'bg-green-500 animate-ping' : 'bg-red-500'}`}></span>
  <span className={`text-xs md:text-sm font-medium ${isConnected ? 'text-green-400' : 'text-red-500'}`}>
    {isConnected ? 'Live Connection' : 'Disconnected'}
  </span>
</div>
      </header>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Live Price Table (Responsive Horizontal Scroll)[cite: 1] */}
        <div className="lg:col-span-2 bg-[#161a1e] p-4 md:p-6 rounded-xl border border-gray-800 shadow-2xl overflow-x-auto">
          <h2 className="text-lg font-semibold text-gray-300 mb-4 flex items-center gap-2">
            📊 Market Watch
          </h2>
          <table className="w-full text-left min-w-[500px]">
            <thead>
              <tr className="text-gray-500 border-b border-gray-800 text-xs uppercase">
                <th className="py-3">Symbol</th>
                <th>Bid</th>
                <th>Ask</th>
                <th>Last Price</th>
                <th>Change</th>
                <th>High</th>
                <th>Low</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-800">
  {Object.entries(prices).map(([sym, tick]) => {
    const price = tick?.lastPrice;
    const change = getPriceChange(sym, price);

    return (
      <tr key={sym} className="hover:bg-[#1e2329] transition">
        <td className="py-3 font-bold">{sym}</td>

        <td className="text-red-400">
          {price ? (price - 0.0001).toFixed(5) : "-"}
        </td>

        <td className="text-green-400">
          {price ? (price + 0.0001).toFixed(5) : "-"}
        </td>

        {/* 🔥 MAIN PRICE WITH COLOR + ARROW */}
        <td className={`font-mono font-bold ${change.color}`}>
          {change.arrow} {price ? price.toFixed(5) : "Loading..."}
        </td>

        {/* 🔥 CHANGE VALUE */}
        <td className={change.color}>
          {change.diff}
        </td>

        <td>
          {tick?.high ? tick.high.toFixed(5) : "-"}
        </td>

        <td>
          {tick?.low ? tick.low.toFixed(5) : "-"}
        </td>
      </tr>
    );
  })}
</tbody>
          </table>
        </div>

        {/* Order Panel[cite: 1] */}
        <div className="bg-[#161a1e] p-6 rounded-xl border border-gray-800 shadow-2xl flex flex-col justify-between">
          <div>
            <h2 className="text-lg font-semibold text-gray-300 mb-6">Quick Trade</h2>
            <div className="space-y-5">
              <div className="bg-[#2b3139] p-3 rounded-lg text-center">
  <p className="text-xs text-gray-400">Current Price</p>
  <p className="text-lg font-bold text-yellow-400">
    {prices[symbol]?.lastPrice
      ? prices[symbol].lastPrice.toFixed(5)
      : "Loading..."}
  </p>
</div>
              <div>
                <label className="text-xs text-gray-500 uppercase font-bold mb-2 block">Select Symbol</label>
                <select 
                  value={symbol}
                  onChange={(e) => setSymbol(e.target.value)} 
                  className="w-full bg-[#2b3139] p-3 rounded-lg border border-gray-700 focus:outline-none focus:border-yellow-500 transition"
                >
                  <option value="EURUSD">EURUSD</option>
                  <option value="GBPUSD">GBPUSD</option>
                  <option value="BTCUSD">BTCUSD</option>
                  <option value="XAUUSD">XAUUSD</option>
                  <option value="USDJPY">USDJPY</option>
                </select>
              </div>
              <div>
                <label className="text-xs text-gray-500 uppercase font-bold mb-2 block">Quantity (Lots)</label>
                <input 
                  type="number" 
                  value={quantity} 
                  onChange={(e) => setQuantity(Number(e.target.value))} 
                  className="w-full bg-[#2b3139] p-3 rounded-lg border border-gray-700 focus:outline-none focus:border-yellow-500"
                />
              </div>
            </div>
          </div>
          
          <div className="grid grid-cols-2 gap-4 mt-8">
            <button 
              onClick={() => handleTrade('Buy')} 
              className="bg-green-600 hover:bg-green-500 py-4 rounded-lg font-black text-white shadow-lg active:transform active:scale-95 transition"
            >
              BUY
            </button>
            <button 
              onClick={() => handleTrade('Sell')} 
              className="bg-red-600 hover:bg-red-500 py-4 rounded-lg font-black text-white shadow-lg active:transform active:scale-95 transition"
            >
              SELL
            </button>
          </div>
        </div>
      </div>


      {/* Positions Summary */}
<div className="mt-8 bg-[#161a1e] p-4 md:p-6 rounded-xl border border-gray-800 shadow-2xl overflow-x-auto">

  <h2 className="text-lg font-semibold text-gray-300 mb-4">
    📈 Position Summary
  </h2>

  <table className="w-full text-left text-sm min-w-[600px]">

    <thead>
      <tr className="text-gray-500 border-b border-gray-800 text-xs uppercase">
        <th className="py-3">Symbol</th>
        <th>Net Qty</th>
        <th>Avg Price</th>
        <th>Market Price</th>
        <th>PnL</th>
      </tr>
    </thead>

    <tbody className="divide-y divide-gray-800">

      {positions.map((p, index) => (

        <tr key={index} className="hover:bg-[#1e2329] transition">

          <td className="py-3 font-bold">
            {p.symbol}
          </td>

          <td className={`font-bold ${
            p.netQuantity >= 0
              ? 'text-green-400'
              : 'text-red-400'
          }`}>
            {p.netQuantity.toFixed(2)}
          </td>

          <td>
            {p.averagePrice?.toFixed(5)}
          </td>

          <td>
            {p.marketPrice?.toFixed(5)}
          </td>

          <td className={`font-bold ${
            p.unrealizedPnL >= 0
              ? 'text-green-400'
              : 'text-red-400'
          }`}>
            {p.unrealizedPnL?.toFixed(2)}
          </td>

        </tr>

      ))}

    </tbody>
  </table>
</div>

      {/* Trade History[cite: 1] */}
      <div className="mt-8 bg-[#161a1e] p-4 md:p-6 rounded-xl border border-gray-800 shadow-2xl overflow-x-auto">
        <h2 className="text-lg font-semibold text-gray-300 mb-4">Trade History</h2>
        <table className="w-full text-left text-sm min-w-[600px]">
          <thead>
            <tr className="text-gray-500 border-b border-gray-800 text-xs uppercase">
              <th className="py-3">Symbol</th>
              <th>Side</th>
              <th>Qty</th>
              <th>Price</th>
              <th>Status</th>
              <th>Time</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-800">
  {currentTrades.map((t) => (
    <tr key={t.id} className="hover:bg-[#1e2329] transition-colors">
      <td className="py-3 font-medium">{t.symbol}</td>

      <td className={`font-bold ${t.side === 'Buy' ? 'text-green-500' : 'text-red-500'}`}>
        {t.side.toUpperCase()}
      </td>

      <td className="font-mono">{t.quantity}</td>

      <td className="font-mono text-gray-300">
        {t.price?.toFixed(5)}
      </td>

      <td>
        <span className="bg-green-900/40 text-green-400 px-2 py-1 rounded text-[10px] font-bold border border-green-800">
          {t.status}
        </span>
      </td>

      <td className="text-gray-500 text-xs">
        {new Date(t.timestamp).toLocaleString()}
      </td>
    </tr>
  ))}
</tbody>
        </table>
        <div className="flex justify-end items-center gap-3 mt-4">
  <button
    onClick={() => setCurrentPage(prev => Math.max(prev - 1, 1))}
    disabled={currentPage === 1}
    className="px-3 py-1 bg-gray-700 rounded disabled:opacity-50"
  >
    Prev
  </button>

  <span className="text-sm text-gray-400">
    Page {currentPage} of {totalPages}
  </span>

  <button
    onClick={() => setCurrentPage(prev => Math.min(prev + 1, totalPages))}
    disabled={currentPage === totalPages}
    className="px-3 py-1 bg-gray-700 rounded disabled:opacity-50"
  >
    Next
  </button>
</div>
      </div>
    </div>
  );
}

export default App;