import { MatPaginatorIntl } from '@angular/material/paginator';

export function frenchPaginator(): MatPaginatorIntl {
  const labels = new MatPaginatorIntl();
  labels.nextPageLabel = 'Page suivante';
  labels.previousPageLabel = 'Page précédente';
  labels.firstPageLabel = 'Première page';
  labels.lastPageLabel = 'Dernière page';
  labels.getRangeLabel = (page, size, length) => length === 0 ? 'Aucun instrument'
    : `${page * size + 1} à ${Math.min((page + 1) * size, length)} sur ${length} instruments`;
  return labels;
}
