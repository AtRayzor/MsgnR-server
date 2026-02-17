export function shallowEquals(
  obj1: object | Record<string, unknown> | null | undefined,
  obj2: object | Record<string, unknown> | null | undefined,
) {
  return shallowEqualsCore(
    obj1 as Record<string, unknown> | null | undefined,
    obj2 as Record<string, unknown> | null | undefined,
  );
}

function shallowEqualsCore(
  obj1: Record<string, unknown> | null | undefined,
  obj2: Record<string, unknown> | null | undefined,
) {
  if (!obj1) return obj1 === obj2;
  if (!obj2) return false;
  if (Object.keys(obj1).length !== Object.keys(obj2).length) {
    return false;
  }

  return Object.keys(obj1).reduce(
    (flag, key) => flag && obj1[key] === obj2[key],
    true,
  );
}
