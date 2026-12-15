import type { Release } from './api'

export type SelectOption = readonly [value: string, label: string]

const supportedFormats = ['vinyl', 'cd', 'cassette'] as const
type Media = typeof supportedFormats[number]
type PackagingOption = readonly [value: string, label: string, formats: readonly Media[]]

export const conditions: SelectOption[] = [
  ['MINT', 'Mint (M)'],
  ['NEAR_MINT', 'Near Mint (NM)'],
  ['VERY_GOOD_PLUS', 'Very Good Plus (VG+)'],
  ['VERY_GOOD', 'Very Good (VG)'],
  ['GOOD_PLUS', 'Good Plus (G+)'],
  ['GOOD', 'Good (G)'],
  ['FAIR', 'Fair (F)'],
  ['POOR', 'Poor (P)'],
]

const packagingOptions: PackagingOption[] = [
  ['STANDARD_SLEEVE', 'Standardomslag', ['vinyl']],
  ['GATEFOLD', 'Vikomslag (gatefold)', ['vinyl']],
  ['TRIFOLD', 'Tredelat vikomslag', ['vinyl']],
  ['PICTURE_SLEEVE', 'Bildomslag', ['vinyl']],
  ['GENERIC_SLEEVE', 'Generiskt omslag', ['vinyl']],
  ['DIE_CUT_SLEEVE', 'Stansat omslag', ['vinyl']],
  ['JEWEL_CASE', 'Jewel case', ['cd']],
  ['SLIM_JEWEL_CASE', 'Slim jewel case', ['cd']],
  ['DOUBLE_JEWEL_CASE', 'Dubbelt jewel case', ['cd']],
  ['FATBOX', 'Fatbox', ['cd']],
  ['SUPER_JEWEL_BOX', 'Super jewel box', ['cd']],
  ['DIGIPAK', 'Digipak', ['cd']],
  ['DIGISLEEVE', 'Digisleeve', ['cd']],
  ['DIGIFILE', 'Digifile', ['cd']],
  ['ECO_WALLET', 'Eco wallet', ['cd']],
  ['LONGBOX', 'Longbox', ['cd']],
  ['CASSETTE_CASE', 'Kassettfodral', ['cassette']],
  ['CASSETTE_SNAP_CASE', 'Kassettfodral med snäpplås', ['cassette']],
  ['CASSETTE_SOFT_CASE', 'Mjukt kassettfodral', ['cassette']],
  ['CARDBOARD_SLEEVE', 'Kartongomslag', supportedFormats],
  ['PAPER_SLEEVE', 'Pappersomslag', supportedFormats],
  ['SLIPCASE', 'Slipcase', supportedFormats],
  ['BOX_SET', 'Box', supportedFormats],
  ['METAL_TIN', 'Metallask', supportedFormats],
  ['HARDCOVER_BOOK', 'Inbunden bok', supportedFormats],
  ['NO_PACKAGING', 'Utan förpackning', supportedFormats],
  ['OTHER', 'Övrigt', supportedFormats],
]

const packagingProperties: PackagingOption[] = [
  ['COLORED_JEWEL_CASE', 'Färgat jewel case', ['cd']],
  ['COLORED_VINYL', 'Färgad vinyl', ['vinyl']],
  ['PICTURE_DISC', 'Picture disc', ['vinyl']],
  ['LIMITED_EDITION', 'Limiterad utgåva', supportedFormats],
  ['SHRINK_WRAPPED', 'Inplastad', supportedFormats],
  ['OBI_STRIP', 'Obi-remsa', supportedFormats],
]

export function getPackagingChoices(formats: Release['formats'] | undefined) {
  const media = formats?.map(format => format.name?.trim().toLowerCase())
    .find((name): name is Media => supportedFormats.some(format => format === name))

  function choices(options: PackagingOption[]): SelectOption[] {
    if (!media) return []
    return options.filter(([, , allowed]) => allowed.includes(media)).map(([value, label]) => [value, label])
  }

  return {
    packaging: choices(packagingOptions),
    packagingProperty: choices(packagingProperties),
  }
}
