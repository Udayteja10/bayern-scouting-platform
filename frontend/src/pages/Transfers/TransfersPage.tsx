import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getTransfers } from '../../api';
import type { Transfer, PageResponse } from '../../types';
import { ArrowLeftRight, ChevronLeft, ChevronRight, TrendingDown, TrendingUp } from 'lucide-react';
import { formatCurrency, formatDate } from '../../utils/format';

function getSeasonLabel(dateStr?: string): string {
  if (!dateStr) return 'Unknown';
  const d = new Date(dateStr);
  if (Number.isNaN(d.getTime())) return 'Unknown';
  const year = d.getFullYear();
  const month = d.getMonth() + 1; // 1-12
  // Football season starts around May/July window
  const startYear = month >= 5 ? year : year - 1;
  return `${startYear}/${String(startYear + 1).slice(-2)}`;
}

const transferTypeColors: Record<string, string> = {
  PERMANENT: 'badge-red',
  LOAN: 'badge-yellow',
  FREE: 'badge-green',
  RETURN_FROM_LOAN: 'badge-blue',
};

const statusColors: Record<string, string> = {
  COMPLETED: 'badge-green',
  RUMOUR: 'badge-yellow',
  NEGOTIATING: 'badge-blue',
  FAILED: 'badge-gray',
};

export default function TransfersPage() {
  const navigate = useNavigate();
  const [data, setData] = useState<PageResponse<Transfer> | null>(null);
  const [page, setPage] = useState(0);
  const [direction, setDirection] = useState<'ALL' | 'IN' | 'OUT'>('ALL');
  const [selectedSeason, setSelectedSeason] = useState<string>('ALL');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    getTransfers(page, 100)
      .then(res => setData(res.data))
      .finally(() => setLoading(false));
  }, [page]);

  const allTransfers = data?.content ?? [];

  const seasonSummaries = useMemo(() => {
    const map = new Map<string, {
      season: string;
      inCount: number;
      outCount: number;
      spend: number;
      income: number;
      transfers: Transfer[];
    }>();

    for (const t of allTransfers) {
      const season = getSeasonLabel(t.transferDate);
      if (!map.has(season)) {
        map.set(season, { season, inCount: 0, outCount: 0, spend: 0, income: 0, transfers: [] });
      }
      const entry = map.get(season)!;
      entry.transfers.push(t);
      const isIn = t.toClubName?.includes('Bayern');
      const isOut = t.fromClubName?.includes('Bayern');
      const fee = t.fee ? Number(t.fee) : 0;
      if (isIn) {
        entry.inCount += 1;
        entry.spend += fee;
      } else if (isOut) {
        entry.outCount += 1;
        entry.income += fee;
      }
    }

    return Array.from(map.values()).sort((a, b) => b.season.localeCompare(a.season));
  }, [allTransfers]);

  const seasonScoped = selectedSeason === 'ALL'
    ? allTransfers
    : allTransfers.filter(t => getSeasonLabel(t.transferDate) === selectedSeason);

  const filteredTransfers = seasonScoped.filter(t => {
    if (direction === 'IN') return t.toClubName?.includes('Bayern');
    if (direction === 'OUT') return t.fromClubName?.includes('Bayern');
    return true;
  });

  const inCount = seasonScoped.filter(t => t.toClubName?.includes('Bayern')).length;
  const outCount = seasonScoped.filter(t => t.fromClubName?.includes('Bayern')).length;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h1 className="text-3xl font-black text-white">Transfers</h1>
          <p className="text-bayern-text-secondary mt-1">
            FC Bayern München transfers in &amp; out (2022/23 – 2026/27)
          </p>
        </div>
        <div className="flex gap-1 p-1 bg-white/5 rounded-xl border border-white/5 self-start">
          {[
            { id: 'ALL' as const, label: `All (${seasonScoped.length})` },
            { id: 'IN' as const, label: `In (${inCount})` },
            { id: 'OUT' as const, label: `Out (${outCount})` },
          ].map(tab => (
            <button
              key={tab.id}
              onClick={() => setDirection(tab.id)}
              className={`px-3 py-1.5 text-xs font-bold rounded-lg transition-all ${
                direction === tab.id
                  ? 'bg-bayern-red text-white shadow-lg shadow-bayern-red/20'
                  : 'text-bayern-text-secondary hover:text-white'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </div>

      {/* Year-wise Breakdown */}
      {!loading && seasonSummaries.length > 0 && (
        <div className="space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-sm font-bold uppercase tracking-wider text-bayern-text-muted">
              Year-wise Breakdown (click a season to filter)
            </h2>
            {selectedSeason !== 'ALL' && (
              <button
                onClick={() => setSelectedSeason('ALL')}
                className="text-xs font-semibold text-bayern-red hover:underline"
              >
                Show all seasons
              </button>
            )}
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
            {seasonSummaries.map(s => {
              const net = s.income - s.spend;
              const isSelected = selectedSeason === s.season;
              return (
                <button
                  key={s.season}
                  onClick={() => setSelectedSeason(isSelected ? 'ALL' : s.season)}
                  className={`card text-left p-4 transition-all border ${
                    isSelected
                      ? 'border-bayern-red bg-bayern-red/10 shadow-lg shadow-bayern-red/10'
                      : 'border-white/5 hover:border-white/20'
                  }`}
                >
                  <div className="flex items-center justify-between mb-2">
                    <span className="text-base font-black text-white">{s.season}</span>
                    <span className="text-[11px] font-mono text-bayern-text-muted">
                      {s.inCount} IN · {s.outCount} OUT
                    </span>
                  </div>
                  <div className="space-y-1 text-xs">
                    <div className="flex items-center justify-between">
                      <span className="text-bayern-text-muted flex items-center gap-1">
                        <TrendingDown size={11} className="text-red-400" /> Spent
                      </span>
                      <span className="font-mono text-red-400">{formatCurrency(s.spend)}</span>
                    </div>
                    <div className="flex items-center justify-between">
                      <span className="text-bayern-text-muted flex items-center gap-1">
                        <TrendingUp size={11} className="text-green-400" /> Income
                      </span>
                      <span className="font-mono text-green-400">{formatCurrency(s.income)}</span>
                    </div>
                    <div className="flex items-center justify-between pt-1 border-t border-white/5 font-bold">
                      <span className="text-bayern-text-secondary">Net</span>
                      <span className={`font-mono ${net >= 0 ? 'text-green-400' : 'text-red-400'}`}>
                        {net >= 0 ? '+' : '-'}{formatCurrency(Math.abs(net))}
                      </span>
                    </div>
                  </div>
                </button>
              );
            })}
          </div>
        </div>
      )}

      <div className="card">
        {loading ? (
          <div className="flex items-center justify-center h-40">
            <div className="w-8 h-8 border-4 border-bayern-red border-t-transparent rounded-full animate-spin" />
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Player</th>
                    <th>From</th>
                    <th></th>
                    <th>To</th>
                    <th>Type</th>
                    <th>Status</th>
                    <th className="text-right">Fee</th>
                    <th>Date</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredTransfers.map(t => (
                    <tr
                      key={t.id}
                      onClick={() => navigate(`/players/${t.playerId}`)}
                      className="cursor-pointer hover:bg-white/5 transition-colors"
                    >
                      <td>
                        <div className="flex items-center gap-2">
                          {t.playerPhotoUrl ? (
                            <img
                              src={t.playerPhotoUrl}
                              alt={t.playerName}
                              className="w-8 h-8 rounded-full object-cover border border-white/10"
                              onError={e => {
                                (e.target as HTMLImageElement).src = `https://ui-avatars.com/api/?name=${encodeURIComponent(t.playerName)}&background=DC052D&color=fff&size=32`;
                              }}
                            />
                          ) : (
                            <div className="w-8 h-8 rounded-full bg-white/10 flex items-center justify-center text-xs font-bold text-white">
                              {t.playerName.charAt(0)}
                            </div>
                          )}
                          <div>
                            <div className="text-sm font-medium text-white">{t.playerName}</div>
                            <div className="text-xs text-bayern-text-muted">{t.position}</div>
                          </div>
                        </div>
                      </td>
                      <td className="text-sm">{t.fromClubName}</td>
                      <td className="text-center text-bayern-text-muted">
                        <ArrowLeftRight size={12} />
                      </td>
                      <td className="text-sm font-medium text-white">{t.toClubName}</td>
                      <td>
                        <span className={`badge ${transferTypeColors[t.type] ?? 'badge-gray'}`}>
                          {t.type?.replace(/_/g, ' ')}
                        </span>
                      </td>
                      <td>
                        <span className={`badge ${statusColors[t.status] ?? 'badge-gray'}`}>
                          {t.status}
                        </span>
                      </td>
                      <td className="text-right font-mono text-sm">
                        {t.fee ? (
                          <span className="text-green-400">{formatCurrency(t.fee)}</span>
                        ) : (
                          <span className="text-bayern-text-muted">Free</span>
                        )}
                      </td>
                      <td className="text-xs">{formatDate(t.transferDate)}</td>
                    </tr>
                  ))}
                  {filteredTransfers.length === 0 && (
                    <tr>
                      <td colSpan={8} className="text-center py-12 text-bayern-text-muted">
                        No transfers found. Trigger a transfer sync to import data.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            {data && data.totalPages > 1 && (
              <div className="flex items-center justify-between mt-4 pt-4 border-t border-bayern-border">
                <span className="text-xs text-bayern-text-muted">
                  Page {data.number + 1} of {data.totalPages}
                </span>
                <div className="flex gap-2">
                  <button
                    onClick={() => setPage(p => Math.max(0, p - 1))}
                    disabled={page === 0}
                    className="btn-ghost p-2 disabled:opacity-40"
                  >
                    <ChevronLeft size={16} />
                  </button>
                  <button
                    onClick={() => setPage(p => Math.min(data.totalPages - 1, p + 1))}
                    disabled={page >= data.totalPages - 1}
                    className="btn-ghost p-2 disabled:opacity-40"
                  >
                    <ChevronRight size={16} />
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}
