
import { useEffect, useState } from 'react'
import './App.css'

async function getError(response) {
  const data = await response
    .json()
    .catch(() => ({}))

  return data.detail
    || data.message
    || data.title
    || `Request failed: ${response.status}`
}

function formatPrice(cents) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(cents / 100)
}

function App() {
  const [token, setToken] = useState(null)
  const [role, setRole] = useState(null)

  const [username, setUsername] = useState('viewer')
  const [password, setPassword] = useState('')
  const [loginError, setLoginError] = useState('')
  const [loggingIn, setLoggingIn] = useState(false)

  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('')
  const [page, setPage] = useState(0)
  const size = 20

  const [result, setResult] = useState({
    items: [],
    page: 0,
    size: 20,
    total: 0,
    totalPages: 0,
  })

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [actionId, setActionId] = useState(null)
  const [refresh, setRefresh] = useState(0)

  async function handleLogin(event) {
    event.preventDefault()
    setLoggingIn(true)
    setLoginError('')

    try {
      const response = await fetch(
        '/api/auth/login',
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            username,
            password,
          }),
        }
      )

      if (!response.ok) {
        throw new Error(await getError(response))
      }

      const data = await response.json()

      setToken(data.accessToken)
      setRole(data.role)
      setPassword('')
      setPage(0)
    } catch (err) {
      setLoginError(err.message)
    } finally {
      setLoggingIn(false)
    }
  }

  function logout(message = '') {
    setToken(null)
    setRole(null)
    setResult({
      items: [],
      page: 0,
      size: 20,
      total: 0,
      totalPages: 0,
    })
    setLoginError(message)
    setNotice('')
    setError('')
  }

  useEffect(() => {
    if (!token) return

    const controller = new AbortController()

    setLoading(true)
    setError('')
    setNotice('')

    const timer = window.setTimeout(
      async () => {
        try {
          const params = new URLSearchParams()

          params.set('q', query)
          params.set('page', String(page))
          params.set('size', String(size))

          if (category) {
            params.set('category', category)
          }

          const response = await fetch(
            `/api/products/search?${params}`,
            {
              headers: {
                Authorization: `Bearer ${token}`,
              },
              signal: controller.signal,
            }
          )

          if (response.status === 401) {
            logout('Session expired. Please sign in.')
            return
          }

          if (!response.ok) {
            throw new Error(
              await getError(response)
            )
          }

          const data = await response.json()

          if (!controller.signal.aborted) {
            setResult(data)
          }
        } catch (err) {
          if (err.name !== 'AbortError') {
            setError(err.message)
          }
        } finally {
          if (!controller.signal.aborted) {
            setLoading(false)
          }
        }
      },
      300
    )

    return () => {
      window.clearTimeout(timer)
      controller.abort()
    }
  }, [
    token,
    query,
    category,
    page,
    refresh,
  ])

  async function handleHide(id) {
    setActionId(id)
    setError('')
    setNotice('')

    try {
      const response = await fetch(
        `/api/products/${encodeURIComponent(id)}` +
        '/visibility',
        {
          method: 'PATCH',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${token}`,
          },
          body: JSON.stringify({
            active: false,
          }),
        }
      )

      if (response.status === 401) {
        logout('Session expired. Please sign in.')
        return
      }

      if (response.status === 403) {
        throw new Error(
          'Only administrators can hide products.'
        )
      }

      if (!response.ok) {
        throw new Error(await getError(response))
      }

      setNotice(`${id} was hidden successfully.`)
      setRefresh(value => value + 1)
    } catch (err) {
      setError(err.message)
    } finally {
      setActionId(null)
    }
  }

  function clearFilters() {
    setQuery('')
    setCategory('')
    setPage(0)
  }

  if (!token) {
    return (
      <main className="login-page">
        <section className="login-card">
          <div className="brand-mark">S</div>

          <p className="eyebrow">
            SEARCHHUB CATALOG
          </p>

          <h1>Welcome back</h1>

          <p className="muted">
            Sign in to explore the product catalog.
          </p>

          {loginError && (
            <div className="alert alert-danger">
              {loginError}
            </div>
          )}

          <form onSubmit={handleLogin}>
            <div className="mb-3">
              <label
                className="form-label"
                htmlFor="username"
              >
                Username
              </label>

              <input
                id="username"
                className="form-control"
                value={username}
                onChange={event =>
                  setUsername(event.target.value)
                }
                autoComplete="username"
                required
              />
            </div>

            <div className="mb-4">
              <label
                className="form-label"
                htmlFor="password"
              >
                Password
              </label>

              <input
                id="password"
                type="password"
                className="form-control"
                value={password}
                onChange={event =>
                  setPassword(event.target.value)
                }
                autoComplete="current-password"
                required
              />
            </div>

            <button
              className="btn btn-primary w-100"
              disabled={loggingIn}
            >
              {loggingIn
                ? 'Signing in...'
                : 'Sign in'}
            </button>
          </form>

          <p className="login-footnote">
            SearchHub · Secure catalog access
          </p>
        </section>
      </main>
    )
  }

  return (
    <main className="dashboard">
      <nav className="navbar topbar">
        <div className="container-fluid">
          <div className="brand">
            <div className="brand-mark small-mark">
              S
            </div>

            <div>
              <strong>SearchHub</strong>
              <span>Product catalog</span>
            </div>
          </div>

          <div className="user-area">
            <span className="role-pill">
              {role}
            </span>

            <button
              className="btn btn-outline-secondary"
              onClick={() => logout()}
            >
              Sign out
            </button>
          </div>
        </div>
      </nav>

      <div className="container py-4 py-lg-5">
        <div className="page-heading">
          <div>
            <p className="eyebrow">
              CATALOG MANAGEMENT
            </p>
            <h1>Find your products</h1>
            <p className="muted">
              Search, filter and explore inventory.
            </p>
          </div>

          <div className="result-count">
            <strong>
              {result.total.toLocaleString()}
            </strong>
            <span>matching products</span>
          </div>
        </div>

        <section className="filter-card">
          <div className="row g-3 align-items-end">
            <div className="col-lg-7">
              <label
                className="form-label"
                htmlFor="search"
              >
                Product name
              </label>

              <input
                id="search"
                className="form-control"
                placeholder="Search by name prefix..."
                value={query}
                maxLength={80}
                onChange={event => {
                  setQuery(event.target.value)
                  setPage(0)
                }}
              />
            </div>

            <div className="col-lg-3">
              <label
                className="form-label"
                htmlFor="category"
              >
                Category
              </label>

              <select
                id="category"
                className="form-select"
                value={category}
                onChange={event => {
                  setCategory(event.target.value)
                  setPage(0)
                }}
              >
                <option value="">All categories</option>
                <option value="TOOLS">Tools</option>
                <option value="OFFICE">Office</option>
                <option value="ELECTRONICS">
                  Electronics
                </option>
              </select>
            </div>

            <div className="col-lg-2">
              <button
                className="btn btn-light w-100"
                onClick={clearFilters}
              >
                Clear filters
              </button>
            </div>
          </div>
        </section>

        {notice && (
          <div className="alert alert-success">
            {notice}
          </div>
        )}

        {error && (
          <div className="alert alert-danger">
            {error}
          </div>
        )}

        <section className="results-card">
          <div className="results-heading">
            <div>
              <h2>Products</h2>
              <p className="muted">
                Active products matching your search
              </p>
            </div>

            {loading && (
              <span className="loading-label">
                <span
                  className="spinner-border spinner-border-sm"
                  aria-hidden="true"
                />
                Searching...
              </span>
            )}
          </div>

          <div className="table-responsive">
            <table className="table align-middle">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Category</th>
                  <th>Price</th>
                  {role === 'ADMIN' && (
                    <th>Action</th>
                  )}
                </tr>
              </thead>

              <tbody>
                {!loading &&
                  result.items.map(product => (
                    <tr key={product.id}>
                      <td>
                        <strong>{product.name}</strong>
                        <small className="product-id">
                          {product.id}
                        </small>
                      </td>

                      <td>
                        <span className="category-pill">
                          {product.category}
                        </span>
                      </td>

                      <td className="price-cell">
                        {formatPrice(
                          product.priceCents
                        )}
                      </td>

                      {role === 'ADMIN' && (
                        <td>
                          <button
                            className="btn btn-sm btn-outline-danger"
                            disabled={
                              actionId === product.id
                            }
                            onClick={() =>
                              handleHide(product.id)
                            }
                          >
                            {actionId === product.id
                              ? 'Hiding...'
                              : 'Hide'}
                          </button>
                        </td>
                      )}
                    </tr>
                  ))}

                {!loading &&
                  result.items.length === 0 && (
                    <tr>
                      <td
                        colSpan={
                          role === 'ADMIN' ? 4 : 3
                        }
                        className="empty-state"
                      >
                        No products found.
                        Try another search.
                      </td>
                    </tr>
                  )}
              </tbody>
            </table>
          </div>

          <div className="pagination-bar">
            <span className="muted">
              {result.total === 0
                ? 'No results'
                : `Showing ${
                    result.items.length
                  } of ${result.total} products`}
            </span>

            <div className="pagination-controls">
              <button
                className="btn btn-outline-secondary"
                disabled={page === 0 || loading}
                onClick={() =>
                  setPage(value => value - 1)
                }
              >
                Previous
              </button>

              <span className="page-label">
                {result.totalPages === 0
                  ? 'No pages'
                  : `Page ${page + 1} of ${
                      result.totalPages
                    }`}
              </span>

              <button
                className="btn btn-outline-secondary"
                disabled={
                  loading ||
                  page + 1 >= result.totalPages
                }
                onClick={() =>
                  setPage(value => value + 1)
                }
              >
                Next
              </button>
            </div>
          </div>
        </section>

        <footer className="app-footer">
          SearchHub · Inventory search platform
        </footer>
      </div>
    </main>
  )
}

export default App
