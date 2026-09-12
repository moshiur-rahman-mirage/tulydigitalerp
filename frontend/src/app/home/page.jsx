"use client";

import { useEffect, useMemo, useState } from "react";
import { FiArrowDownRight, FiArrowLeft, FiArrowUpRight, FiCalendar, FiChevronRight, FiClock, FiCreditCard, FiDollarSign, FiFilter, FiRefreshCw, FiSearch, FiTrendingUp } from "react-icons/fi";
import axiosInstance from "@/app/utils/axiosInstance";

const money = (value = 0) => `৳ ${Number(value).toLocaleString("en-BD", { maximumFractionDigits: 2 })}`;
const isoDate = (date) => date.toISOString().slice(0, 10);

function rangeFor(period) {
  const end = new Date();
  const start = new Date(end);
  if (period === "Today") start.setHours(0, 0, 0, 0);
  if (period === "This week") start.setDate(end.getDate() - 6);
  if (period === "This month") start.setDate(1);
  if (period === "This year") { start.setMonth(0, 1); }
  return { fromDate: isoDate(start), toDate: isoDate(end) };
}

function MetricCard({ payable, data, onClick }) {
  return <button type="button" onClick={onClick} className={`group relative overflow-hidden rounded-[22px] p-6 text-left shadow-[0_18px_45px_rgba(29,47,43,0.08)] transition hover:-translate-y-1 hover:shadow-[0_24px_50px_rgba(29,47,43,0.14)] ${payable ? "bg-[#163f3a] text-white" : "bg-[#f1a24b] text-[#172d2b]"}`}>
    <div className={`absolute -right-10 -top-10 h-36 w-36 rounded-full border-[20px] ${payable ? "border-[#2e665d]" : "border-[#f8c77f]"}`} />
    <div className="relative flex items-start justify-between"><div><span className={`inline-flex items-center gap-2 text-xs font-bold uppercase tracking-[0.18em] ${payable ? "text-[#9dd6c4]" : "text-[#60401f]"}`}>{payable ? <FiArrowUpRight /> : <FiArrowDownRight />} {payable ? "I owe" : "People owe me"}</span><p className="mt-5 text-[clamp(2rem,4vw,3.25rem)] font-semibold tracking-[-0.06em]">{money(data.total)}</p><p className={`mt-2 text-sm ${payable ? "text-[#b3d8cf]" : "text-[#684521]"}`}>{data.partyCount} parties · {data.transactionCount} outstanding transactions</p></div><span className={`rounded-full p-3 ${payable ? "bg-[#26574f] text-[#b9e5d8]" : "bg-[#f8c77f] text-[#66421e]"}`}><FiDollarSign size={21} /></span></div>
    <div className={`relative mt-7 flex items-center justify-between border-t pt-4 text-xs font-semibold ${payable ? "border-[#397168] text-[#b3d8cf]" : "border-[#d88939] text-[#684521]"}`}><span>{money(data.overdue)} overdue</span><span className="flex items-center gap-1 transition group-hover:gap-2">Explore details <FiChevronRight /></span></div>
  </button>;
}

function EmptyState({ loading, error, onRetry }) {
  if (loading) return <div className="flex min-h-60 items-center justify-center text-sm text-[#71857f]"><FiRefreshCw className="mr-2 animate-spin" /> Loading financial data...</div>;
  if (error) return <div className="flex min-h-60 flex-col items-center justify-center text-center"><p className="font-semibold text-[#b55f2c]">Dashboard data could not be loaded.</p><p className="mt-1 text-sm text-[#71857f]">{error}</p><button type="button" onClick={onRetry} className="mt-4 rounded-lg bg-[#e6f3ee] px-4 py-2 text-sm font-bold text-[#238a78]">Try again</button></div>;
  return null;
}

export default function Page() {
  const [summary, setSummary] = useState(null);
  const [period, setPeriod] = useState("This month");
  const [view, setView] = useState("overview");
  const [ledger, setLedger] = useState("payable");
  const [selectedGroup, setSelectedGroup] = useState("");
  const [selectedParty, setSelectedParty] = useState(null);
  const [transactionDetail, setTransactionDetail] = useState(null);
  const [transactionLoading, setTransactionLoading] = useState(false);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [reload, setReload] = useState(0);

  useEffect(() => {
    const zid = localStorage.getItem("zid");
    if (!zid) { setError("No business session was found."); setLoading(false); return; }
    const load = async () => {
      setLoading(true); setError("");
      try { const response = await axiosInstance.get("/api/dashboard/summary", { params: { zid, ...rangeFor(period) } }); setSummary(response.data); }
      catch (requestError) { setError(requestError.response?.data?.message || "Please check that the backend is running."); }
      finally { setLoading(false); }
    };
    load();
  }, [period, reload]);

  const data = summary?.[ledger === "payable" ? "payable" : "receivable"];
  const groups = data?.groups || [];
  const selectedGroupData = groups.find((group) => group.name === selectedGroup);
  const visibleParties = (selectedGroupData?.parties || []).filter((party) => `${party.name} ${party.code}`.toLowerCase().includes(search.toLowerCase()));
  const activity = [...(summary?.payable?.activity || []), ...(summary?.receivable?.activity || [])].sort((a, b) => String(b.date).localeCompare(String(a.date))).slice(0, 5);
  const openLedger = (nextLedger) => { setLedger(nextLedger); setView("groups"); setSelectedGroup(""); setSelectedParty(null); setSearch(""); };
  const goBack = () => { if (view === "transactions") { setView("parties"); setSelectedParty(null); } else if (view === "parties") setView("groups"); else { setView("overview"); setSelectedGroup(""); } };
  const openTransaction = async (transaction) => {
    const zid = localStorage.getItem("zid");
    const reference = transaction.reference;
    const endpoint = reference.startsWith("INV") || reference.startsWith("SLR")
      ? `/api/sales/${zid}/${reference}`
      : reference.startsWith("PUR") || reference.startsWith("GRN")
        ? `/api/receive/${zid}/${reference}`
        : `/api/paymentandcollection/${zid}/${reference}`;
    setTransactionLoading(true);
    try { const response = await axiosInstance.get(endpoint); setTransactionDetail(response.data); }
    catch { setTransactionDetail({ error: "Transaction details are not available for this reference." }); }
    finally { setTransactionLoading(false); }
  };

  return <main className="min-h-full bg-[#f5f7f3] px-4 py-6 text-[#213a36] sm:px-6 lg:px-8"><div className="mx-auto max-w-[1480px]">
    <header className="mb-8 flex flex-col justify-between gap-5 lg:flex-row lg:items-end"><div><p className="mb-2 text-xs font-bold uppercase tracking-[0.2em] text-[#238a78]">TulyDigital / overview</p><h1 className="text-3xl font-semibold tracking-[-0.04em] text-[#173b36] sm:text-4xl">{view === "overview" ? "Financial control center" : ledger === "payable" ? "I owe" : "People owe me"}</h1><p className="mt-2 max-w-2xl text-sm text-[#71857f]">{view === "overview" ? "Know what is due, who is waiting, and where every balance comes from." : "Follow the balance from group to party to the transactions behind it."}</p></div><div className="flex flex-wrap items-center gap-2"><div className="flex items-center gap-2 rounded-xl border border-[#dce5df] bg-white px-3 py-2 text-sm text-[#547069]"><FiCalendar /><select value={period} onChange={(event) => setPeriod(event.target.value)} className="bg-transparent font-semibold outline-none"><option>Today</option><option>This week</option><option>This month</option><option>This year</option></select></div><button type="button" onClick={() => setReload((value) => value + 1)} className="rounded-xl border border-[#dce5df] bg-white p-3 text-[#547069] hover:border-[#238a78]" title="Refresh dashboard"><FiRefreshCw /></button><button type="button" className="rounded-xl border border-[#dce5df] bg-white p-3 text-[#547069] hover:border-[#238a78]" title="Filter dashboard"><FiFilter /></button></div></header>
    {loading || error || !summary ? <EmptyState loading={loading} error={error} onRetry={() => setReload((value) => value + 1)} /> : <>
      {view !== "overview" && <div className="mb-5 flex items-center gap-2 text-sm"><button type="button" onClick={goBack} className="flex items-center gap-2 rounded-lg px-2 py-1 font-semibold text-[#238a78] hover:bg-[#e6f1ed]"><FiArrowLeft /> Back</button><span className="text-[#b0bfba]">/</span><button type="button" onClick={() => setView("overview")} className="text-[#71857f] hover:text-[#238a78]">Dashboard</button><span className="text-[#b0bfba]">/</span><span className="font-semibold text-[#38534c]">{ledger === "payable" ? "I owe" : "People owe me"}</span>{view !== "groups" && <><span className="text-[#b0bfba]">/</span><span className="font-semibold text-[#38534c]">{view === "parties" ? selectedGroup : selectedParty?.name}</span></>}</div>}
      {view === "overview" && <><section className="grid gap-5 lg:grid-cols-2"><MetricCard payable data={summary.payable} onClick={() => openLedger("payable")} /><MetricCard data={summary.receivable} onClick={() => openLedger("receivable")} /></section><section className="mt-6 grid gap-5 xl:grid-cols-[0.8fr_1.2fr]"><div className="rounded-[22px] border border-[#e2e9e3] bg-white p-5"><p className="text-xs font-bold uppercase tracking-[0.16em] text-[#849792]">Attention needed</p><h2 className="mt-1 text-xl font-semibold">Current overdue balances</h2><div className="mt-5 grid gap-3 sm:grid-cols-2 xl:grid-cols-1"><button type="button" onClick={() => openLedger("payable")} className="flex items-center justify-between rounded-2xl bg-[#fff5e9] p-4 text-left"><span><span className="block text-sm font-semibold">Payables overdue</span><span className="text-xs text-[#849792]">{summary.payable.partyCount} supplier parties</span></span><span className="font-bold text-[#b96829]">{money(summary.payable.overdue)}</span></button><button type="button" onClick={() => openLedger("receivable")} className="flex items-center justify-between rounded-2xl bg-[#e9f5f1] p-4 text-left"><span><span className="block text-sm font-semibold">Receivables overdue</span><span className="text-xs text-[#849792]">{summary.receivable.partyCount} customer parties</span></span><span className="font-bold text-[#238a78]">{money(summary.receivable.overdue)}</span></button></div></div><div className="rounded-[22px] border border-[#e2e9e3] bg-white p-5"><div className="flex items-center justify-between"><div><p className="text-xs font-bold uppercase tracking-[0.16em] text-[#849792]">Period activity</p><h2 className="mt-1 text-xl font-semibold">Recent invoices, purchases and settlements</h2></div><span className="rounded-full bg-[#f4f8f5] px-3 py-1 text-xs font-bold text-[#547069]">{period}</span></div><div className="mt-3">{activity.length ? activity.map((item) => <div key={`${item.partyCode}-${item.reference}`} className="flex items-center justify-between border-b border-[#edf1ed] py-3 last:border-0"><span className="flex items-center gap-3"><span className={`rounded-xl p-2 ${item.direction === "reduction" ? "bg-[#e5f3ef] text-[#238a78]" : "bg-[#fff0df] text-[#c87531]"}`}>{item.direction === "reduction" ? <FiArrowDownRight /> : <FiArrowUpRight />}</span><span><span className="block text-sm font-semibold">{item.reference} · {item.partyName}</span><span className="text-xs text-[#849792]">{item.type} · {item.date || "No date"}</span></span></span><span className="font-bold">{money(item.amount)}</span></div>) : <p className="py-8 text-sm text-[#849792]">No activity for this period.</p>}</div></div></section></>}
      {view !== "overview" && <section className="rounded-[22px] border border-[#e2e9e3] bg-white p-5"><div className="mb-5 flex items-center justify-between"><div><p className="text-xs font-bold uppercase tracking-[0.16em] text-[#849792]">Current outstanding balance</p><p className="mt-1 text-3xl font-semibold">{money(view === "groups" ? data.total : selectedParty?.total || 0)}</p></div><div className="relative w-72"><FiSearch className="absolute left-3 top-3 text-[#9aada6]" /><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search parties" className="w-full rounded-xl border border-[#dce5df] py-2.5 pl-9 text-sm" /></div></div>{view === "groups" && <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">{groups.map((group) => <button type="button" key={group.name} onClick={() => { setSelectedGroup(group.name); setView("parties"); }} className="rounded-2xl border border-[#e3ebe5] p-5 text-left hover:border-[#5ba996]"><FiTrendingUp className="text-[#238a78]" /><h3 className="mt-5 font-semibold">{group.name}</h3><p className="mt-1 text-sm text-[#849792]">{group.parties.length} parties</p><p className="mt-5 text-2xl font-bold">{money(group.total)}</p></button>)}</div>}{view === "parties" && <div className="overflow-x-auto"><table className="w-full min-w-[680px] text-left"><thead className="bg-[#f7f9f6] text-xs uppercase text-[#849792]"><tr><th className="px-5 py-3">Party</th><th className="px-5 py-3">Outstanding</th><th className="px-5 py-3">Overdue</th><th className="px-5 py-3">Entries</th><th /></tr></thead><tbody>{visibleParties.map((party) => <tr key={party.code} className="border-t border-[#edf1ed]"><td className="px-5 py-4"><span className="block font-semibold">{party.name}</span><span className="text-xs text-[#849792]">{party.code}</span></td><td className="px-5 py-4 font-bold">{money(party.total)}</td><td className="px-5 py-4 text-[#b96829]">{party.overdue ? money(party.overdue) : "—"}</td><td className="px-5 py-4">{party.transactions.length}</td><td className="px-5 py-4 text-right"><button type="button" onClick={() => { setSelectedParty(party); setView("transactions"); }} className="rounded-lg bg-[#e6f3ee] px-3 py-2 text-xs font-bold text-[#238a78]">Open ledger <FiChevronRight className="inline" /></button></td></tr>)}</tbody></table></div>}{view === "transactions" && selectedParty && <div className="overflow-x-auto"><h2 className="mb-4 text-xl font-semibold">{selectedParty.name}</h2><table className="w-full min-w-[850px] text-left"><thead className="border-b text-xs uppercase text-[#849792]"><tr><th className="px-3 py-3">Reference</th><th className="px-3 py-3">Date / due</th><th className="px-3 py-3 text-right">Amount</th><th className="px-3 py-3">Entry</th><th className="px-3 py-3 text-right">Balance impact</th></tr></thead><tbody>{selectedParty.transactions.map((transaction) => <tr key={`${transaction.reference}-${transaction.date}`} className="border-b border-[#edf1ed]"><td className="px-3 py-4 font-bold text-[#238a78]">{transaction.reference}<span className="block text-xs font-normal text-[#849792]">{transaction.type}</span></td><td className="px-3 py-4 text-sm">{transaction.date || "—"}<span className="block text-xs text-[#849792]">Due {transaction.dueDate || "—"}</span></td><td className="px-3 py-4 text-right">{money(transaction.amount)}</td><td className="px-3 py-4">{transaction.direction === "reduction" ? "Payment / collection" : "Purchase / invoice"}</td><td className="px-3 py-4 text-right font-bold">{transaction.balanceImpact < 0 ? "−" : "+"}{money(Math.abs(transaction.balanceImpact))}</td></tr>)}</tbody></table></div>}</section>}
    </>}
  </div></main>;
}
