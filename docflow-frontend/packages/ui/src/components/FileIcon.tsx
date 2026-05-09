const iconMap: Record<string, string> = {
  pdf: '📄', docx: '📝', doc: '📝', xlsx: '📊', xls: '📊',
  pptx: '📽️', ppt: '📽️', png: '🖼️', jpg: '🖼️', jpeg: '🖼️',
  gif: '🖼️', webp: '🖼️', svg: '🖼️', md: '📖', html: '🌐',
  txt: '📃', csv: '📊', zip: '📦',
};

export function FileIcon({ extension, size = 'md' }: { extension?: string; size?: 'sm' | 'md' | 'lg' }) {
  const sizeClass = { sm: 'text-lg', md: 'text-2xl', lg: 'text-4xl' }[size];
  return <span className={sizeClass}>{iconMap[extension?.toLowerCase() || ''] || '📎'}</span>;
}
