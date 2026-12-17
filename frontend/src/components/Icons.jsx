// Icônes en SVG "trait", qui prennent la couleur du texte (currentColor).
// aria-hidden : elles sont décoratives, le texte à côté porte le sens.

function Svg({ children, size = 24 }) {
  return (
    <svg
      aria-hidden="true"
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      {children}
    </svg>
  )
}

export function IconHome(props) {
  return <Svg {...props}><path d="M4 11l8-7 8 7v9h-5v-6h-6v6H4z" /></Svg>
}

export function IconTrophy(props) {
  return (
    <Svg {...props}>
      <path d="M8 4h8v5a4 4 0 01-8 0z" />
      <path d="M8 6H5a3 3 0 003 4M16 6h3a3 3 0 01-3 4M12 13v4M8 20h8" />
    </Svg>
  )
}

export function IconUser(props) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="8" r="4" />
      <path d="M4 20c1.5-4 4.5-6 8-6s6.5 2 8 6" />
    </Svg>
  )
}

export function IconChevronRight(props) {
  return <Svg size={20} {...props}><path d="M9 6l6 6-6 6" /></Svg>
}

export function IconChevronLeft(props) {
  return <Svg size={18} {...props}><path d="M15 6l-6 6 6 6" /></Svg>
}

export function IconAlert(props) {
  return (
    <Svg size={18} {...props}>
      <circle cx="12" cy="12" r="9" />
      <path d="M12 7v6M12 16.5v.5" />
    </Svg>
  )
}

export function IconCheck(props) {
  return (
    <Svg size={18} {...props}>
      <circle cx="12" cy="12" r="9" />
      <path d="M8 12.5l2.5 2.5L16 9.5" />
    </Svg>
  )
}

export function IconShare(props) {
  return (
    <Svg size={18} {...props}>
      <circle cx="18" cy="5" r="2.5" />
      <circle cx="6" cy="12" r="2.5" />
      <circle cx="18" cy="19" r="2.5" />
      <path d="M8.2 10.8l7.6-4.4M8.2 13.2l7.6 4.4" />
    </Svg>
  )
}

export function IconBall(props) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="12" r="9" />
      <path d="M12 7l3.5 2.5-1.3 4.1h-4.4L8.5 9.5z" />
    </Svg>
  )
}
