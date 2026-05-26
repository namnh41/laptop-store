// Cache module-level — chỉ fetch 1 lần suốt session
let _cache = null
let _promise = null

const DATA_URL = 'https://raw.githubusercontent.com/kenzouno1/DiaGioiHanhChinhVN/master/data.json'

export async function loadAllProvinces() {
    if (_cache) return _cache
    if (_promise) return _promise
    _promise = fetch(DATA_URL)
        .then(r => r.json())
        .then(data => { _cache = data; return data })
        .catch(() => { _promise = null; return [] })
    return _promise
}
