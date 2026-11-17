import { ParamMap } from '@angular/router';
import { instrumentTypes } from '../../core/catalogue.models';

export function catalogueQuery(params: ParamMap): Record<string, string> {
  const query: Record<string, string> = { taille: '6', tri: 'nom', direction: 'ASC', page: '0' };
  const search = params.get('recherche')?.trim().slice(0, 255);
  if (search) query['recherche'] = search;
  const type = params.get('type');
  if (instrumentTypes.some((item) => item.value === type)) query['type'] = type!;
  const maximum = params.get('maximum') ?? '';
  if (/^\d{1,10}(\.\d{1,2})?$/.test(maximum)) query['maximum'] = maximum;
  if (params.get('disponible') === 'true') query['disponible'] = 'true';
  const sort = params.get('ordre');
  if (sort === 'prix-asc' || sort === 'prix-desc') {
    query['tri'] = 'prix';
    query['direction'] = sort === 'prix-desc' ? 'DESC' : 'ASC';
  }
  const page = Number(params.get('page'));
  if (Number.isInteger(page) && page >= 0 && page <= 1_000_000) query['page'] = String(page);
  return query;
}
