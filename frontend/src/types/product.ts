export type Condition =
  | "NEW"
  | "MINT"
  | "NEAR_MINT"
  | "VERY_GOOD_PLUS"
  | "VERY_GOOD"
  | "GOOD_PLUS"
  | "GOOD"
  | "FAIR"
  | "POOR"

export type Packaging =
  | "STANDARD_SLEEVE"
  | "GATEFOLD"
  | "TRIFOLD"
  | "PICTURE_SLEEVE"
  | "GENERIC_SLEEVE"
  | "DIE_CUT_SLEEVE"
  | "JEWEL_CASE"
  | "SLIM_JEWEL_CASE"
  | "DOUBLE_JEWEL_CASE"
  | "FATBOX"
  | "SUPER_JEWEL_BOX"
  | "DIGIPAK"
  | "DIGISLEEVE"
  | "DIGIFILE"
  | "ECO_WALLET"
  | "LONGBOX"
  | "CASSETTE_CASE"
  | "CASSETTE_SNAP_CASE"
  | "CASSETTE_SOFT_CASE"
  | "CARDBOARD_SLEEVE"
  | "PAPER_SLEEVE"
  | "SLIPCASE"
  | "BOX_SET"
  | "METAL_TIN"
  | "HARDCOVER_BOOK"
  | "NO_PACKAGING"
  | "OTHER"

export type PackagingProperty =
  | "COLORED_JEWEL_CASE"
  | "COLORED_VINYL"
  | "PICTURE_DISC"
  | "LIMITED_EDITION"
  | "SHRINK_WRAPPED"
  | "OBI_STRIP"

export type MusicProductResponse = {
  id: number
  albumId: number
  albumTitle: string
  artists: string[]
  discogsReleaseId: number
  packaging: Packaging
}

export type MusicStockResponse = {
  stockItemId: number
  mediaCondition: Condition
  sleeveCondition: Condition
  price: number
  quantity: number
  reservedQuantity: number
  availableQuantity: number
}

export type CreateMusicProductRequest = {
  discogsReleaseId: number
  albumId: number
  packaging: Packaging
  packagingProperty: PackagingProperty
  pressing: string
}

export type AlbumResponse = {
  id: number
  name: string
  discogsMasterId: number
}

export type CreateAlbumRequest = {
  name: string
  artistsIds: number[]
  genreIds: number[]
  info: string
}