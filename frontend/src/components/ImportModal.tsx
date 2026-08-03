import { useRef, useState } from 'react'
import { Upload, FileSpreadsheet, AlertTriangle, CheckCircle2, X } from 'lucide-react'
import { Modal, Button, cn } from './ui'
import { api, getErrorMessage } from '../lib/api'
import type { ImportPreviewRow, ImportReport } from '../types'
import { formatCurrency, formatDate } from '../lib/format'

export function ImportModal({ open, onClose, onImported }: { open: boolean; onClose: () => void; onImported: () => void }) {
  const fileRef = useRef<HTMLInputElement>(null)
  const [rows, setRows] = useState<ImportPreviewRow[] | null>(null)
  const [fileName, setFileName] = useState('')
  const [loading, setLoading] = useState(false)
  const [committing, setCommitting] = useState(false)
  const [report, setReport] = useState<ImportReport | null>(null)
  const [error, setError] = useState<string | null>(null)

  const reset = () => {
    setRows(null)
    setFileName('')
    setReport(null)
    setError(null)
    if (fileRef.current) fileRef.current.value = ''
  }

  const handleClose = () => {
    reset()
    onClose()
  }

  const handleFile = async (file: File) => {
    setError(null)
    setLoading(true)
    try {
      const form = new FormData()
      form.append('file', file)
      const { data } = await api.post<ImportPreviewRow[]>('/import-export/import/preview', form)
      setRows(data)
      setFileName(file.name)
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  const handleCommit = async () => {
    if (!rows) return
    setError(null)
    setCommitting(true)
    try {
      const { data } = await api.post<ImportReport>('/import-export/import/commit', rows)
      setReport(data)
      setRows(null)
      onImported()
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setCommitting(false)
    }
  }

  const validCount = rows?.filter((r) => r.valida).length ?? 0

  return (
    <Modal
      open={open}
      title="Importar transações (CSV)"
      onClose={handleClose}
      size="lg"
      footer={
        report ? (
          <Button onClick={handleClose}>Concluir</Button>
        ) : rows ? (
          <>
            <Button variant="secondary" onClick={reset}>
              Trocar arquivo
            </Button>
            <Button onClick={handleCommit} loading={committing} disabled={validCount === 0}>
              Confirmar importação ({validCount})
            </Button>
          </>
        ) : undefined
      }
    >
      {error && (
        <div className="mb-4 flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-600 dark:border-red-500/30 dark:bg-red-500/10 dark:text-red-400">
          <AlertTriangle className="h-4 w-4 shrink-0" />
          {error}
        </div>
      )}

      {!rows && !report && (
        <div>
          <label
            className="flex cursor-pointer flex-col items-center justify-center gap-3 rounded-2xl border-2 border-dashed border-slate-300 bg-slate-50 px-6 py-12 text-center transition-colors hover:border-brand-500 hover:bg-brand-50 dark:border-slate-700 dark:bg-slate-900/40 dark:hover:border-brand-500 dark:hover:bg-brand-500/5"
            onDragOver={(e) => e.preventDefault()}
            onDrop={(e) => {
              e.preventDefault()
              const file = e.dataTransfer.files?.[0]
              if (file) handleFile(file)
            }}
          >
            <input
              ref={fileRef}
              type="file"
              accept=".csv"
              className="hidden"
              onChange={(e) => {
                const file = e.target.files?.[0]
                if (file) handleFile(file)
              }}
            />
            <Upload className="h-10 w-10 text-brand-600 dark:text-brand-400" />
            <div>
              <p className="font-medium text-slate-700 dark:text-slate-200">
                Arraste um arquivo CSV aqui ou clique para selecionar
              </p>
              <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
                Colunas esperadas: descricao, valor, data (AAAA-MM-DD) e categoria
              </p>
            </div>
          </label>
          {loading && <p className="mt-3 text-center text-sm text-slate-500">Processando arquivo...</p>}
        </div>
      )}

      {rows && !report && (
        <div>
          <div className="mb-3 flex items-center justify-between">
            <p className="flex items-center gap-2 text-sm font-medium text-slate-700 dark:text-slate-200">
              <FileSpreadsheet className="h-4 w-4 text-brand-600" />
              {fileName}
            </p>
            <p className="text-sm text-slate-500">
              {validCount} válida(s) · {rows.length - validCount} inválida(s)
            </p>
          </div>
          <div className="max-h-72 overflow-y-auto rounded-xl border border-slate-200 dark:border-slate-800">
            <table className="w-full text-left text-sm">
              <thead className="sticky top-0 bg-slate-100 text-xs uppercase tracking-wide text-slate-500 dark:bg-slate-800 dark:text-slate-400">
                <tr>
                  <th className="px-3 py-2">Descrição</th>
                  <th className="px-3 py-2">Valor</th>
                  <th className="px-3 py-2">Data</th>
                  <th className="px-3 py-2">Categoria</th>
                  <th className="px-3 py-2">Tipo</th>
                  <th className="px-3 py-2">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {rows.map((row, i) => (
                  <tr key={i} className={cn(row.valida ? '' : 'bg-red-50/50 dark:bg-red-500/5')}>
                    <td className="px-3 py-2">{row.descricao}</td>
                    <td className="px-3 py-2">{formatCurrency(row.valor)}</td>
                    <td className="px-3 py-2">{formatDate(row.data)}</td>
                    <td className="px-3 py-2">{row.categoriaNome}</td>
                    <td className="px-3 py-2">
                      <span className={row.tipo === 'RECEITA' ? 'text-brand-600 dark:text-brand-400' : 'text-red-500'}>
                        {row.tipo}
                      </span>
                    </td>
                    <td className="px-3 py-2 text-xs">
                      {row.valida ? (
                        <span className="inline-flex items-center gap-1 text-emerald-600 dark:text-emerald-400">
                          <CheckCircle2 className="h-3.5 w-3.5" /> OK
                        </span>
                      ) : (
                        <span className="inline-flex items-center gap-1 text-red-500">
                          <X className="h-3.5 w-3.5" /> {row.erroMensagem ?? 'Inválida'}
                        </span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {report && (
        <div className="flex flex-col items-center gap-4 py-6 text-center">
          <div className="flex h-16 w-16 items-center justify-center rounded-full bg-emerald-100 text-emerald-600 dark:bg-emerald-500/15 dark:text-emerald-400">
            <CheckCircle2 className="h-8 w-8" />
          </div>
          <div>
            <p className="text-lg font-semibold text-slate-900 dark:text-white">Importação concluída</p>
            <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
              {report.sucessos} de {report.totalLinhas} transações importadas com sucesso
            </p>
          </div>
          {report.falhas > 0 && (
            <p className="rounded-xl bg-amber-50 px-4 py-2 text-sm text-amber-700 dark:bg-amber-500/10 dark:text-amber-400">
              {report.falhas} linha(s) foram rejeitadas durante a importação.
            </p>
          )}
        </div>
      )}
    </Modal>
  )
}