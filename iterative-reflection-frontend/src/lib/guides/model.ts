/** Pure rules of the guide page viewer (R18.2): "Page n of m" with Previous/Next. */
export function guidePageState(page: number, pageCount: number) {
  return { label: `Page ${page} of ${pageCount}`, hasPrev: page > 1, hasNext: page < pageCount };
}
