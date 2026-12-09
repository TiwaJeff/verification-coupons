export type SocialNetworkId = 'instagram' | 'facebook' | 'linkedin' | 'twitter' | 'discord';

export interface SocialNetworkItem {
  readonly id: SocialNetworkId;
  readonly label: string;
}

export const FOOTER_SERVICE_BRANDS: readonly string[] = [
  'Neosurf',
  'PCS',
  'Amazon',
  'Google Play',
  'Transcash',
  'Steam',
] as const;

export const FOOTER_SOCIAL_NETWORKS: readonly SocialNetworkItem[] = [
  { id: 'instagram', label: 'Instagram' },
  { id: 'facebook', label: 'Facebook' },
  { id: 'linkedin', label: 'LinkedIn' },
  { id: 'twitter', label: 'Twitter' },
  { id: 'discord', label: 'Discord' },
] as const;

export const FOOTER_LEGAL_NOTICE = {
  regulatoryText:
    'Copyright © 2004 - 2025 NS Cards France SAS NS Cards France SAS, is a company registered in France under Company Number SIREN 478502321, Neosurf operates across EEA and EU under Narvi Payments Oy Ab. Narvi Payments Oy Ab is a licensed e-money institution with the right to execute activities related to the issuance of e-money around the European Union licensed by FIN-FSA (Finnish Financial Supervisory Authority',
  registeredAddress:
    'Registered address: NS CARDS FRANCE SAS 10 rue Vandrezanne, 75013 Paris, France',
} as const;
