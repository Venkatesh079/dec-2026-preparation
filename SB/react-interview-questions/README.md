# React Interview Questions from Basic to Advanced

50 questions with answers, JavaScript and JSX examples, and practical interview pitfalls. Work through questions 1–15 for fundamentals, 16–35 for intermediate skills, and 36–50 for advanced topics.

Examples use function components and modern React. React 19 features are labeled. Snippets are independent educational examples: import the named Hooks from `react` and supply application-specific components and services where indicated. They are not a complete runnable application.

## Basic questions

### 1. What is React?

React is a JavaScript library for building user interfaces from reusable components. You describe the UI for the current data; React coordinates rendering and updates.

```jsx
function Greeting() {
  return <h1>Hello, React!</h1>;
}
```

**Interview point:** React handles UI rendering; applications commonly add frameworks or libraries for routing and data management.

### 2. What is JSX?

JSX is a syntax extension that lets JavaScript express UI markup. A build tool transforms it into JavaScript calls. Curly braces embed expressions; they do not accept statements such as `if` directly.

```jsx
const name = 'Asha';
const heading = <h1>Hello, {name.toUpperCase()}</h1>;
```

Use `className` for CSS classes and close tags, including `<img />`. See [Writing markup with JSX](https://react.dev/learn/writing-markup-with-jsx).

### 3. What is a component?

A component is a reusable unit of UI. Function components return React nodes, such as JSX, text, or `null`. Component names begin with a capital letter.

```jsx
function Badge({ label }) {
  return <span className="badge">{label}</span>;
}

function App() {
  return <Badge label="New" />;
}
```

Define components at module scope; nesting component definitions can cause state resets.

### 4. What are props?

Props are inputs supplied by a parent. A component must treat its props as read-only. Default parameters handle missing or `undefined` values.

```jsx
function Avatar({ name, size = 48 }) {
  return <div style={{ width: size, height: size }}>{name[0]}</div>;
}

// Usage: <Avatar name="Ravi" size={64} />
```

Passing `null` does not activate the default value. See [Passing props](https://react.dev/learn/passing-props-to-a-component).

### 5. What is state, and how is it different from props?

Props come from a parent; state is memory owned by a component instance. A state setter requests a render with a new value.

```jsx
function Counter({ initialCount = 0 }) {
  const [count, setCount] = useState(initialCount);
  return <button onClick={() => setCount(c => c + 1)}>{count}</button>;
}
```

Changing `initialCount` later does not automatically reset `count`. See [State](https://react.dev/learn/state-a-components-memory).

### 6. How do you handle events?

Pass a function to an event prop. Calling it while constructing JSX executes it during rendering.

```jsx
function SaveButton() {
  function handleSave() {
    console.log('Save requested');
  }
  return <button onClick={handleSave}>Save</button>;
}
```

For arguments, use `onClick={() => removeItem(id)}`. See [Responding to events](https://react.dev/learn/responding-to-events).

### 7. How does conditional rendering work?

Use JavaScript conditions to choose which nodes to return.

```jsx
function Inbox({ messages }) {
  if (messages.length === 0) return <p>No messages</p>;
  return <p>{messages.length} unread messages</p>;
}
```

Use `count > 0 && <Badge />`; `count && <Badge />` renders `0` when the count is zero. See [Conditional rendering](https://react.dev/learn/conditional-rendering).

### 8. How do you render a list, and why are keys important?

Use `map()` and supply stable keys unique among siblings. Keys help React match items across insertions, deletions, and reordering.

```jsx
function UserList({ users }) {
  return <ul>{users.map(user => <li key={user.id}>{user.name}</li>)}</ul>;
}
```

Avoid random keys. Array indexes are risky for lists that reorder or contain stateful children. `key` is not passed as a normal prop. See [Rendering lists](https://react.dev/learn/rendering-lists).

### 9. What is a Fragment?

A Fragment groups nodes without adding a DOM wrapper.

```jsx
function NameFields() {
  return (
    <>
      <label htmlFor="name">Name</label>
      <input id="name" />
    </>
  );
}
```

Use `<Fragment key={id}>` when a mapped group needs a key; the short syntax cannot take one.

### 10. What is a controlled input?

A controlled input gets its current value from React state. Its change handler updates that state synchronously.

```jsx
function NameInput() {
  const [name, setName] = useState('');
  return <input aria-label="Name" value={name}
    onChange={event => setName(event.target.value)} />;
}
```

For checkboxes, use `checked` and `event.target.checked`. See [Input reference](https://react.dev/reference/react-dom/components/input).

### 11. What is an uncontrolled input?

An uncontrolled input stores its current value in the DOM. Use `defaultValue` for initialization and read values through form submission or a ref.

```jsx
function SearchForm() {
  function handleSubmit(event) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    console.log(data.get('query'));
  }
  return <form onSubmit={handleSubmit}>
    <input name="query" defaultValue="React" aria-label="Search" />
    <button type="submit">Search</button>
  </form>;
}
```

Do not switch an input between controlled and uncontrolled during its lifetime.

### 12. What does lifting state up mean?

Move shared state into the closest common ancestor and pass values and callbacks down. Both children then use one source of truth.

```jsx
function SearchPage() {
  const [query, setQuery] = useState('');
  return <>
    <SearchBox query={query} onQueryChange={setQuery} />
    <SearchResults query={query} />
  </>;
}
```

Here `SearchBox` calls `onQueryChange(newValue)`. See [Sharing state](https://react.dev/learn/sharing-state-between-components).

### 13. What are children and composition?

`children` contains content nested inside a component. Composition builds complex interfaces by combining smaller components.

```jsx
function Card({ title, children }) {
  return <section><h2>{title}</h2>{children}</section>;
}

// Usage:
// <Card title="Profile"><p>Frontend developer</p></Card>
```

Composition often avoids large components with many unrelated Boolean configuration props.

### 14. How do you style React components?

Use CSS classes, CSS Modules, or another styling system. The `style` prop takes a JavaScript object with camelCase property names.

```jsx
function Status({ active }) {
  return <span className={active ? 'active' : 'inactive'}
    style={{ paddingInline: 8 }}>
    {active ? 'Online' : 'Offline'}
  </span>;
}
```

Numeric values receive pixel units for many properties, but unitless properties such as `opacity` remain unitless.

### 15. What is one-way data flow?

Parents pass data down through props. Children request changes by calling callbacks supplied by their parents.

```jsx
function Parent() {
  const [selected, setSelected] = useState(null);
  return <Item selected={selected === 'A'} onSelect={() => setSelected('A')} />;
}

function Item({ selected, onSelect }) {
  return <button onClick={onSelect}>{selected ? 'Selected' : 'Select'}</button>;
}
```

This makes ownership and updates easier to trace. See [Thinking in React](https://react.dev/learn/thinking-in-react).

## Intermediate questions

### 16. What are Hooks, and what rules must they follow?

Hooks let function components use React features. Call Hooks such as `useState` and `useEffect` at the top level of components or custom Hooks, before conditional returns.

```jsx
function Profile({ enabled }) {
  const [name, setName] = useState('');
  if (!enabled) return null;
  return <input aria-label="Name" value={name}
    onChange={e => setName(e.target.value)} />;
}
```

Do not call these Hooks inside loops, conditions, or ordinary event handlers. The React 19 `use` API has different conditional-call rules. See [Rules of Hooks](https://react.dev/reference/rules/rules-of-hooks).

### 17. Why does state still have its old value after calling a setter?

Each render receives a state snapshot. Calling a setter requests another render; it does not change variables captured by the current handler. [State as a snapshot](https://react.dev/learn/state-as-a-snapshot).

```jsx
function handleClick() {
  setCount(count + 1);
  console.log(count); // Value from this render
}
```

Avoid describing state setters as ordinary promises; `await setCount(...)` does not wait for a committed render.

### 18. When should you use functional state updates?

Use an updater when the next state depends on pending previous state. React processes queued updater functions in order.

```jsx
function incrementThreeTimes() {
  setCount(c => c + 1);
  setCount(c => c + 1);
  setCount(c => c + 1);
}
// Increases the count by 3.
```

Three calls to `setCount(count + 1)` in the same handler each request the same next value. See [Queueing state updates](https://react.dev/learn/queueing-a-series-of-state-updates).

### 19. Why should state updates be immutable?

Treat state objects and arrays as read-only. Create new containers for changed data so existing render snapshots remain intact.

```jsx
setUser(previous => ({ ...previous, name: 'Maya' }));
setTodos(previous => previous.map(todo =>
  todo.id === id ? { ...todo, done: true } : todo
));
```

Spread is shallow: copy every changed level of nested data. See [Updating objects](https://react.dev/learn/updating-objects-in-state).

### 20. What is useEffect for?

An Effect synchronizes a component with an external system after a commit, such as subscribing to browser events. It is usually unnecessary for calculating values from props and state.

```jsx
useEffect(() => {
  function handleResize() {
    console.log(window.innerWidth);
  }
  window.addEventListener('resize', handleResize);
  return () => window.removeEventListener('resize', handleResize);
}, []);
```

Cleanup runs before a changed Effect is set up again and on unmount. See [useEffect](https://react.dev/reference/react/useEffect).

### 21. How does the Effect dependency array work?

Include every reactive value read by the Effect. React compares dependencies using `Object.is`.

```jsx
useEffect(() => {
  const connection = createConnection(roomId);
  connection.connect();
  return () => connection.disconnect();
}, [roomId]);
```

No array means after every commit; `[]` means no reactive dependencies. Development Strict Mode can still run an extra setup/cleanup cycle. Do not suppress dependency lint errors to force a schedule. See [Effect dependencies](https://react.dev/learn/removing-effect-dependencies).

### 22. What is a stale closure?

A callback captures values from the render that created it. If retained, it can keep reading older values.

```jsx
useEffect(() => {
  const id = setInterval(() => {
    setCount(previous => previous + 1);
  }, 1000);
  return () => clearInterval(id);
}, []);
```

The updater avoids capturing `count`. It does not solve missing dependencies for every other value a callback might read.

### 23. What is useRef, and how is it different from state?

A ref retains a mutable value across renders. Changing `ref.current` does not request rendering; state changes do.

```jsx
function FocusInput() {
  const inputRef = useRef(null);
  return <>
    <input ref={inputRef} aria-label="Search" />
    <button onClick={() => inputRef.current?.focus()}>Focus</button>
  </>;
}
```

Refs suit DOM access and timer IDs. Values displayed in the UI usually belong in state. See [Referencing values with refs](https://react.dev/learn/referencing-values-with-refs).

### 24. What is a custom Hook?

A custom Hook packages reusable stateful logic. Its name starts with `use`. Separate calls share logic, but their state remains independent.

```jsx
function useToggle(initial = false) {
  const [value, setValue] = useState(initial);
  const toggle = () => setValue(previous => !previous);
  return [value, toggle];
}

function Details() {
  const [open, toggle] = useToggle();
  return <button onClick={toggle}>{open ? 'Hide' : 'Show'}</button>;
}
```

See [Reusing logic with custom Hooks](https://react.dev/learn/reusing-logic-with-custom-hooks).

### 25. When should you use useReducer?

Use a reducer when related state transitions benefit from centralized, explicit update logic. Reducers must be pure and return the next state.

```jsx
function reducer(state, action) {
  switch (action.type) {
    case 'increment': return { count: state.count + 1 };
    case 'reset': return { count: 0 };
    default: throw new Error('Unknown action');
  }
}

const [state, dispatch] = useReducer(reducer, { count: 0 });
// In a handler: dispatch({ type: 'increment' });
```

It is an organizational choice, not an automatic performance optimization. See [useReducer](https://react.dev/reference/react/useReducer).

### 26. What problem does Context solve?

Context lets descendants read a value without explicitly passing it through every intermediate component.

```jsx
const ThemeContext = createContext('light');

function App() {
  return <ThemeContext.Provider value="dark"><Toolbar /></ThemeContext.Provider>;
}

function Toolbar() {
  const theme = useContext(ThemeContext);
  return <button className={theme}>Save</button>;
}
```

Context distributes values; it does not itself define state update logic. See [Passing data with context](https://react.dev/learn/passing-data-deeply-with-context).

### 27. How can Context cause unnecessary renders?

Consumers update when the provider value changes. A freshly created object has a different identity on each render.

```jsx
const value = useMemo(() => ({ user, login }), [user, login]);
return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
```

This helps only if dependencies are stable. Split unrelated contexts and keep state near its consumers. `memo` does not block updates from a context the component reads. See [useContext optimization](https://react.dev/reference/react/useContext#optimizing-re-renders-when-passing-objects-and-functions).

### 28. What is derived state, and why should you avoid duplicating it?

If a value can be calculated from current props or state, calculate it during rendering. Duplicating it introduces synchronization work and inconsistent intermediate values.

```jsx
function Cart({ items }) {
  const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  return <p>Total: {total.toFixed(2)}</p>;
}
```

Do not add an Effect just to copy this total into state. See [Choosing state structure](https://react.dev/learn/choosing-the-state-structure).

### 29. How do you avoid race conditions when fetching in an Effect?

Ensure an older request cannot overwrite the result of a newer one. This example ignores obsolete responses and handles loading and errors.

```jsx
function User({ id }) {
  const [result, setResult] = useState({ status: 'loading' });
  useEffect(() => {
    let ignore = false;
    setResult({ status: 'loading' });
    async function load() {
      try {
        const response = await fetch(`/api/users/${encodeURIComponent(id)}`);
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        const user = await response.json();
        if (!ignore) setResult({ status: 'success', user });
      } catch (error) {
        if (!ignore) setResult({ status: 'error', error });
      }
    }
    load();
    return () => { ignore = true; };
  }, [id]);
  if (result.status === 'loading') return <p>Loading...</p>;
  if (result.status === 'error') return <p role="alert">Could not load user</p>;
  return <h1>{result.user.name}</h1>;
}
```

Ignoring does not cancel network activity. Framework loaders and query caches can also address caching, deduplication, and request waterfalls. See [Fetching with Effects](https://react.dev/reference/react/useEffect#fetching-data-with-effects).

### 30. What does Strict Mode do?

Strict Mode enables development checks that expose impure rendering and missing cleanup. These include extra component renders and extra Effect setup/cleanup cycles.

```jsx
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';

createRoot(document.getElementById('root')).render(
  <StrictMode><App /></StrictMode>
);
```

These checks do not run in production. Fix missing cleanup instead of hiding repeated setup with a ref guard. See [StrictMode](https://react.dev/reference/react/StrictMode).

### 31. What does React.memo do?

`memo` can skip a parent-driven render when props compare equal. By default, each prop is compared with `Object.is`. Local state and consumed context can still trigger updates.

```jsx
const UserRow = memo(function UserRow({ name }) {
  return <li>{name}</li>;
});
```

It is a performance optimization, not a correctness guarantee. A new object or function prop can defeat the default comparison. See [memo](https://react.dev/reference/react/memo).

### 32. What is the difference between useMemo and useCallback?

`useMemo` caches a calculation result; `useCallback` caches a function identity while dependencies stay equal.

```jsx
const visibleItems = useMemo(
  () => items.filter(item => item.name.includes(query)),
  [items, query]
);
const handleSelect = useCallback(id => setSelectedId(id), []);
```

Use them for measured costs or identity-sensitive consumers. Neither should be required for correctness. See [useMemo](https://react.dev/reference/react/useMemo) and [useCallback](https://react.dev/reference/react/useCallback).

### 33. How do you reset a component's state?

State is associated with component type and position in the tree. A different key tells React to treat a component as a different instance.

```jsx
function Conversation({ recipient }) {
  return <MessageEditor key={recipient.id} recipient={recipient} />;
}
```

Switching recipients resets the editor's local state. Remounting also resets refs and runs cleanup. See [Preserving and resetting state](https://react.dev/learn/preserving-and-resetting-state).

### 34. What are portals?

Portals render children into another DOM container while preserving their place in the React tree. They are useful for dialogs and overlays.

```jsx
import { createPortal } from 'react-dom';

function Overlay({ children }) {
  return createPortal(<div className="overlay">{children}</div>, document.body);
}
```

Context and event propagation follow the React tree. A portal alone does not provide dialog focus management, keyboard handling, or accessibility. See [createPortal](https://react.dev/reference/react-dom/createPortal).

### 35. What is an Error Boundary?

An Error Boundary displays fallback UI when a descendant throws during rendering. A conventional boundary uses class lifecycle methods.

```jsx
import { Component } from 'react';

class ErrorBoundary extends Component {
  state = { failed: false };
  static getDerivedStateFromError() {
    return { failed: true };
  }
  componentDidCatch(error, info) {
    console.error(error, info.componentStack);
  }
  render() {
    return this.state.failed ? <p>Something went wrong</p> : this.props.children;
  }
}
// Usage: <ErrorBoundary><Profile /></ErrorBoundary>
```

Boundaries do not generally catch event-handler errors, arbitrary asynchronous callback errors, or errors in the boundary itself. See [Catching rendering errors](https://react.dev/reference/react/Component#catching-rendering-errors-with-an-error-boundary).

## Advanced questions

### 36. What are rendering, reconciliation, and committing?

During rendering, React calls components to calculate UI. Reconciliation matches the new tree with the previous one using identity information such as types and keys. During commit, React applies the necessary DOM changes.

```jsx
return expanded ? <section><Details /></section> : <section />;
```

Here the section can remain while its child changes. Rendering does not imply that every DOM node changes; work can also be abandoned before commit. See [Render and commit](https://react.dev/learn/render-and-commit).

### 37. What is concurrent rendering, and what does useTransition do?

React can interrupt and restart non-urgent rendering to prioritize urgent work. `useTransition` marks state updates as non-urgent and exposes pending status. It does not move JavaScript computation to another thread.

```jsx
const [tab, setTab] = useState('home');
const [isPending, startTransition] = useTransition();

function selectTab(nextTab) {
  startTransition(() => setTab(nextTab));
}
// Render a pending indicator with isPending and content based on tab.
```

Keep controlled text input updates urgent. See [useTransition](https://react.dev/reference/react/useTransition).

### 38. When would you use useDeferredValue?

Use it when an expensive part of the UI can temporarily display an older value while urgent input updates immediately.

```jsx
const SlowResults = memo(function SlowResults({ query }) {
  return <SearchResults query={query} />;
});

function Search() {
  const [query, setQuery] = useState('');
  const deferredQuery = useDeferredValue(query);
  return <>
    <input aria-label="Search" value={query}
      onChange={e => setQuery(e.target.value)} />
    <SlowResults query={deferredQuery} />
  </>;
}
```

Deferring is not a fixed-delay debounce and does not itself prevent network requests. See [useDeferredValue](https://react.dev/reference/react/useDeferredValue).

### 39. How do lazy and Suspense support code splitting?

`lazy` loads a component's code on demand. A Suspense boundary shows fallback content if a descendant suspends while rendering.

```jsx
import { lazy, Suspense } from 'react';

const Reports = lazy(() => import('./Reports.jsx'));

function App() {
  return <Suspense fallback={<p>Loading reports...</p>}>
    <Reports />
  </Suspense>;
}
```

The imported module must provide the expected default component export. Declare `lazy` at module scope. See [lazy](https://react.dev/reference/react/lazy).

### 40. Does Suspense automatically handle fetch calls in useEffect?

No. Suspense responds to supported sources that suspend during rendering, including lazy component loading and reading a compatible Promise with `use`. An ordinary Effect fetch needs its own loading state.

```jsx
function Message({ messagePromise }) {
  const message = use(messagePromise); // React 19
  return <p>{message}</p>;
}

// messagePromise must come from a stable, supported source.
// <Suspense fallback={<p>Loading...</p>}>
//   <Message messagePromise={messagePromise} />
// </Suspense>
```

Do not create a new fetch Promise on every client render. Rejections can be handled by an Error Boundary. See [Suspense](https://react.dev/reference/react/Suspense) and [use](https://react.dev/reference/react/use).

### 41. What is the difference between useEffect and useLayoutEffect?

`useLayoutEffect` runs after DOM updates but before browser repaint, so it suits layout measurement that must affect the first visible frame. It blocks painting. Ordinary Effects generally allow painting first, although interaction timing can vary.

```jsx
const panelRef = useRef(null);
const [height, setHeight] = useState(0);

useLayoutEffect(() => {
  setHeight(panelRef.current.getBoundingClientRect().height);
}, []);

return <div ref={panelRef}>Measured height: {height}</div>;
```

Prefer `useEffect` when pre-paint measurement is unnecessary. This example measures at mount; resizing requires additional observation. See [useLayoutEffect](https://react.dev/reference/react/useLayoutEffect).

### 42. What are server rendering and hydration?

Server rendering generates HTML on the server. Hydration attaches React behavior to that existing HTML in the browser. The first client render must match the server output.

```jsx
import { hydrateRoot } from 'react-dom/client';

hydrateRoot(document.getElementById('root'), <App />);
```

Rendering `Date.now()`, random values, or browser-only conditions can produce mismatches unless handled deliberately. Frameworks usually coordinate server rendering, data transfer, and hydration. See [hydrateRoot](https://react.dev/reference/react-dom/client/hydrateRoot).

### 43. How are Server Components different from Client Components?

In a framework supporting React Server Components, Server Components can read server resources and avoid shipping their component implementation to the browser. Interactive components need a client boundary. Server Components are distinct from server-rendering HTML.

```jsx
// LikeButton.jsx — client module
'use client';
import { useState } from 'react';

export default function LikeButton() {
  const [liked, setLiked] = useState(false);
  return <button onClick={() => setLiked(v => !v)}>
    {liked ? 'Liked' : 'Like'}
  </button>;
}
```

`'use client'` establishes a module dependency boundary; it does not mean the component can never be rendered to initial HTML on the server. Props crossing the boundary must be supported serializable values. See [Server Components](https://react.dev/reference/rsc/server-components) and [use client](https://react.dev/reference/rsc/use-client).

### 44. How does useActionState simplify form submissions?

In React 19, it manages state returned by an Action and exposes a pending flag. Passing its returned Action to a form integrates submission with React's Action handling.

```jsx
import { useActionState } from 'react';

async function subscribe(previousState, formData) {
  try {
    await saveSubscription(formData.get('email')); // Application service
    return { message: 'Subscribed' };
  } catch {
    return { message: 'Subscription failed. Try again.' };
  }
}

function SubscribeForm() {
  const [state, action, pending] = useActionState(subscribe, { message: '' });
  return <form action={action}>
    <input type="email" name="email" aria-label="Email" required />
    <button disabled={pending}>{pending ? 'Saving...' : 'Subscribe'}</button>
    <p aria-live="polite">{state.message}</p>
  </form>;
}
```

The Action receives previous state before its submitted arguments. Server authorization and validation remain necessary for server writes. See [useActionState](https://react.dev/reference/react/useActionState).

### 45. What is optimistic UI, and how does useOptimistic help?

Optimistic UI displays an expected result while an operation is pending. React 19's `useOptimistic` layers temporary updates over the authoritative value during an Action.

```jsx
function LikeButton({ liked, saveLike }) {
  const [optimisticLiked, setOptimisticLiked] = useOptimistic(liked);
  const [error, setError] = useState('');
  const [pending, startTransition] = useTransition();

  function like() {
    setError('');
    startTransition(async () => {
      setOptimisticLiked(true);
      try {
        await saveLike(); // Must update authoritative parent/cache state on success
      } catch {
        setError('Could not save your like');
      }
    });
  }
  return <>
    <button onClick={like} disabled={pending || optimisticLiked}>
      {optimisticLiked ? 'Liked' : 'Like'}
    </button>
    <p role="status">{error}</p>
  </>;
}
```

When the Action finishes, the authoritative value determines the UI. Plan failure feedback, duplicate prevention, and reconciliation with the server. See [useOptimistic](https://react.dev/reference/react/useOptimistic).

### 46. When would you use useSyncExternalStore?

Use it to subscribe to mutable stores outside React with a consistent snapshot contract. Prefer ordinary state for data React owns.

```jsx
const subscribe = notify => {
  window.addEventListener('online', notify);
  window.addEventListener('offline', notify);
  return () => {
    window.removeEventListener('online', notify);
    window.removeEventListener('offline', notify);
  };
};
const getSnapshot = () => navigator.onLine;
const getServerSnapshot = () => true;

function ConnectionStatus() {
  const online = useSyncExternalStore(subscribe, getSnapshot, getServerSnapshot);
  return <p>{online ? 'Online' : 'Offline'}</p>;
}
```

Snapshots must stay referentially stable while the store is unchanged. The server snapshot must agree with the initial hydration snapshot; this example uses `true` as a shared initial assumption. See [useSyncExternalStore](https://react.dev/reference/react/useSyncExternalStore).

### 47. How do you investigate and fix a slow React screen?

Measure first: determine whether the cost is rendering, network activity, JavaScript computation, layout, or painting. Profile a representative interaction before choosing an optimization.

```jsx
import { Profiler } from 'react';

function recordRender(id, phase, actualDuration) {
  console.log({ id, phase, actualDuration });
}

// <Profiler id="Results" onRender={recordRender}>
//   <Results items={items} />
// </Profiler>
```

Possible fixes include moving state closer to its owner, removing Effect loops, virtualizing long lists, splitting code, and memoizing measured expensive work. React Compiler can automate memoization when configured, so avoid assuming manual memoization is always necessary. See [Profiler](https://react.dev/reference/react/Profiler) and [React Compiler](https://react.dev/learn/react-compiler).

### 48. How should you test a React component?

Test observable behavior: what the user sees and can do. Prefer accessible roles and names over implementation details. This example assumes React Testing Library, user-event, and a configured test runner.

```jsx
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import Counter from './Counter';

test('increments when clicked', async () => {
  const user = userEvent.setup();
  render(<Counter initialCount={0} />);
  await user.click(screen.getByRole('button', { name: '0' }));
  expect(screen.getByRole('button', { name: '1' })).toBeTruthy();
});
```

Also test loading, errors, and keyboard behavior where relevant. Avoid asserting internal Hook call counts or exact render counts as normal product behavior.

### 49. How do you build accessible React forms?

Use semantic elements, associated labels, keyboard-friendly controls, and programmatically connected errors. `useId` generates an ID suitable for accessibility relationships.

```jsx
function EmailField({ error }) {
  const id = useId();
  const errorId = `${id}-error`;
  return <>
    <label htmlFor={id}>Email</label>
    <input id={id} name="email" type="email"
      aria-invalid={Boolean(error)}
      aria-describedby={error ? errorId : undefined} />
    {error && <p id={errorId} role="alert">{error}</p>}
  </>;
}
```

`useId` is not a replacement for stable data keys in lists. Use actual buttons for actions and anchors for navigation. See [useId](https://react.dev/reference/react/useId).

### 50. How would you design a scalable React application?

Separate responsibilities according to ownership and lifecycle. Keep transient UI state local, share cross-cutting values intentionally, and give server data a strategy for caching, retries, invalidation, and request cancellation.

```text
src/
  app/                 routing, application providers, error boundaries
  features/
    products/          product screens, components, hooks, API integration
    checkout/          checkout screens and business interactions
  shared/
    ui/                reusable accessible UI components
    api/               transport and shared error handling
```

**Example:** A product filter input owns its immediate text state; committed filters can live in the URL; product results live in a query cache; a cart may need shared client state plus server persistence. Do not duplicate all four in a single global store by default.

**Interview discussion:** Explain route-level loading and error boundaries, permissions enforced on the server, code splitting, accessibility, testing, monitoring, and how you would measure performance. Architecture should follow actual product constraints.

## Practice method

Answer each question aloud, write its example without copying, and explain one failure case. For advanced topics, describe a real scenario, the tradeoff you chose, and how you verified the result.

Official documentation links accompany framework-specific topics. Documentation checked November 30, 2026; unversioned documentation can change over time.
