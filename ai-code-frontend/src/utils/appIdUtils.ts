/**
 * App ID helpers.
 *
 * Backend IDs are Java Long values and can exceed Number.MAX_SAFE_INTEGER.
 * Keep IDs as strings in route params and API calls to avoid precision loss.
 */
export function toAppIdString(appId: string | number | undefined): string | undefined {
  if (appId === undefined || appId === null) {
    return undefined
  }
  return String(appId)
}

export function isValidAppId(appId: string | number | undefined): boolean {
  if (appId === undefined || appId === null) {
    return false
  }
  return /^\d+$/.test(String(appId)) && Number(appId) > 0
}

export function getSafeAppIdString(appId: string | number | undefined): string | undefined {
  if (!isValidAppId(appId)) {
    return undefined
  }
  return toAppIdString(appId)
}

export function getAppIdForApi(appId: string | number | undefined): string | undefined {
  return getSafeAppIdString(appId)
}
