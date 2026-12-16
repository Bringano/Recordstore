import { useState } from 'react'
import type { StockInput } from './api'
import { conditions, type SelectOption } from './stockOptions'

function Options({ values }: { values: SelectOption[] }) {
  return <>{values.map(([value, name]) => <option key={value} value={value}>{name}</option>)}</>
}

export function readStockInput(fields: FormData): StockInput {
  const itemType = fields.get('itemType') === 'NEW' ? 'NEW' : 'SECOND_HAND'
  return {
    itemType,
    quantity: Number(fields.get('quantity')),
    price: Number(fields.get('price')),
    mediaCondition: itemType === 'NEW' ? null : String(fields.get('mediaCondition') ?? ''),
    sleeveCondition: itemType === 'NEW' ? null : String(fields.get('sleeveCondition') ?? ''),
  }
}

export function ReleasePackagingFields({ packagingChoices, allowAlbumSelection = false }: {
  packagingChoices: { packaging: SelectOption[]; packagingProperty: SelectOption[] }
  allowAlbumSelection?: boolean
}) {
  return <fieldset className="registration-fields">
    <legend>{allowAlbumSelection ? 'Utgåva' : 'Förpackning och pressning'}</legend>
    <label>Förpackning
      <select name="packaging" disabled={!packagingChoices.packaging.length}>
        <option value="">Ej angiven</option><Options values={packagingChoices.packaging} />
      </select>
    </label>
    <label>Egenskap
      <select name="packagingProperty" disabled={!packagingChoices.packagingProperty.length}>
        <option value="">Ej angiven</option><Options values={packagingChoices.packagingProperty} />
      </select>
    </label>
    <label>Pressning<input name="pressing" maxLength={255} placeholder="Valfritt" /></label>
    {allowAlbumSelection && <label>Befintligt album-ID<input name="albumId" type="number" min="1" step="1" max={Number.MAX_SAFE_INTEGER} placeholder="Valfritt" /></label>}
  </fieldset>
}

export function StockRegistrationFields({ existing, albumInfo, onAlbumInfoChange, packagingChoices }: {
  existing: boolean
  albumInfo: string
  onAlbumInfoChange: (value: string) => void
  packagingChoices: { packaging: SelectOption[]; packagingProperty: SelectOption[] }
}) {
  return (
    <>
      {!existing && <ReleasePackagingFields packagingChoices={packagingChoices} allowAlbumSelection />}
      <label>Albuminformation
        <textarea name="albumInfo" value={albumInfo} onChange={event => onAlbumInfoChange(event.target.value)} rows={4} maxLength={255}
          aria-describedby="album-info-hint" />
      </label>
      <p className="muted album-info-hint" id="album-info-hint">Valfritt. Texten delas av alla utgåvor av albumet.</p>
      <StockIntakeFields />
    </>
  )
}

export function StockIntakeFields() {
  const [isNew, setIsNew] = useState(true)
  return (
      <fieldset className="registration-fields">
        <legend>Lageruppgifter</legend>
        <label>Vara
          <select name="itemType" value={isNew ? 'NEW' : 'SECOND_HAND'} onChange={event => setIsNew(event.target.value === 'NEW')}>
            <option value="NEW">Ny</option><option value="SECOND_HAND">Second hand</option>
          </select>
        </label>
        <label>Antal exemplar<input name="quantity" type="number" min="1" max="2147483647" step="1" defaultValue="1" required /></label>
        <label>Skivans skick
          <select key={'media-' + isNew} name="mediaCondition" disabled={isNew} defaultValue={isNew ? 'NEW' : ''} required>
            {isNew ? <option value="NEW">New (ny)</option> : <><option value="">Välj skick</option><Options values={conditions} /></>}
          </select>
        </label>
        <label>Omslagets skick
          <select key={'sleeve-' + isNew} name="sleeveCondition" disabled={isNew} defaultValue={isNew ? 'NEW' : ''} required>
            {isNew ? <option value="NEW">New (ny)</option> : <><option value="">Välj skick</option><Options values={conditions} /></>}
          </select>
        </label>
        <label>Försäljningspris per exemplar<input name="price" type="number" min="0.01" max="9999999999.99" step="0.01" required /></label>
      </fieldset>
  )
}
