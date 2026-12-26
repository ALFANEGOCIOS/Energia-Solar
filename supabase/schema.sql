-- ============================================================================
-- Energía Solar Cuba — Esquema gratuito de Directorio Solar para Supabase
-- (Con imágenes en Storage + publicación exclusiva para Administrador)
-- ============================================================================
-- Cómo configurar:
-- 1. Crea un proyecto gratuito en https://supabase.com (sin tarjeta).
-- 2. Ve a SQL Editor -> New query -> pega todo este script -> Run.
-- 3. Ve a Authentication -> Sign In / Providers -> Email:
--    - Mantén activo "Email".
--    - DESACTIVA "Allow new users to sign up" (para que nadie más se registre).
-- 4. Ve a Authentication -> Users -> Add user -> Create new user:
--    - Crea tu único usuario administrador (tu correo + contraseña segura).
--    - Copia su UUID (columna User UID).
-- 5. Regístralo como admin ejecutando en SQL Editor:
--      INSERT INTO public.admin_users (user_id, email)
--      VALUES ('PEGA_AQUI_EL_UUID', 'tu-correo@ejemplo.com')
--      ON CONFLICT (user_id) DO NOTHING;
-- 6. Copia tu Project URL y tu clave pública 'anon' (Project Settings -> API)
--    y configúralas en el panel Secrets de AI Studio como:
--      SUPABASE_URL
--      SUPABASE_ANON_KEY
--    ¡NUNCA coloques la clave 'service_role' dentro de la app ni en tu web!
-- ============================================================================

-- 1. Tabla principal de artículos y kits solares
CREATE TABLE IF NOT EXISTS public.solar_listings (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  title TEXT NOT NULL,
  category TEXT NOT NULL CHECK (category IN (
    'Paneles solares',
    'Inversores',
    'Baterías LiFePO4',
    'Baterías AGM',
    'Reguladores MPPT',
    'Cables y protecciones',
    'Kits completos',
    'Instalación',
    'Mantenimiento'
  )),
  price_usd NUMERIC(10, 2) NOT NULL CHECK (price_usd > 0),
  province TEXT NOT NULL DEFAULT 'La Habana',
  municipality TEXT NOT NULL DEFAULT 'Playa',
  description TEXT NOT NULL DEFAULT '',
  image_url TEXT,
  seller_name TEXT NOT NULL DEFAULT 'Energía Solar Cuba',
  whatsapp_phone TEXT NOT NULL,
  seller_type TEXT NOT NULL DEFAULT 'Tienda' CHECK (seller_type IN ('Tienda', 'Instalador', 'Particular')),
  rating NUMERIC(2, 1) NOT NULL DEFAULT 5.0 CHECK (rating >= 1.0 AND rating <= 5.0),
  review_count INTEGER NOT NULL DEFAULT 0,
  is_featured BOOLEAN NOT NULL DEFAULT false,
  is_verified BOOLEAN NOT NULL DEFAULT true,
  is_active BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Migración segura si ya ejecutaste una versión anterior de esta tabla:
ALTER TABLE public.solar_listings
  ADD COLUMN IF NOT EXISTS image_url TEXT;

-- 2. Tabla privada de administradores autorizados
CREATE TABLE IF NOT EXISTS public.admin_users (
  user_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  email TEXT UNIQUE NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.admin_users ENABLE ROW LEVEL SECURITY;
-- Sin políticas públicas: ningún cliente puede leer o modificar la lista de admins.

-- 3. Función auxiliar para validar si el usuario autenticado es admin
CREATE OR REPLACE FUNCTION public.is_solar_admin()
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  SELECT EXISTS (
    SELECT 1
    FROM public.admin_users
    WHERE user_id = auth.uid()
  );
$$;

REVOKE ALL ON FUNCTION public.is_solar_admin() FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.is_solar_admin() TO anon, authenticated;

-- 4. Seguridad Row Level Security (RLS) en solar_listings
ALTER TABLE public.solar_listings ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Lectura publica de catalogo activo" ON public.solar_listings;
CREATE POLICY "Lectura publica de catalogo activo"
  ON public.solar_listings
  FOR SELECT
  TO anon, authenticated
  USING (is_active = true OR public.is_solar_admin());

DROP POLICY IF EXISTS "Solo admin puede insertar catalogo" ON public.solar_listings;
CREATE POLICY "Solo admin puede insertar catalogo"
  ON public.solar_listings
  FOR INSERT
  TO authenticated
  WITH CHECK (public.is_solar_admin());

DROP POLICY IF EXISTS "Solo admin puede actualizar catalogo" ON public.solar_listings;
CREATE POLICY "Solo admin puede actualizar catalogo"
  ON public.solar_listings
  FOR UPDATE
  TO authenticated
  USING (public.is_solar_admin())
  WITH CHECK (public.is_solar_admin());

DROP POLICY IF EXISTS "Solo admin puede eliminar catalogo" ON public.solar_listings;
CREATE POLICY "Solo admin puede eliminar catalogo"
  ON public.solar_listings
  FOR DELETE
  TO authenticated
  USING (public.is_solar_admin());

-- 5. Bucket público de Supabase Storage para las imágenes de los equipos/kits
INSERT INTO storage.buckets (id, name, public)
VALUES ('solar-images', 'solar-images', true)
ON CONFLICT (id) DO NOTHING;

-- Políticas de Storage: cualquiera puede ver imágenes, solo el Admin puede subir/editar/borrar
DROP POLICY IF EXISTS "Imagenes solares publicas" ON storage.objects;
CREATE POLICY "Imagenes solares publicas"
  ON storage.objects
  FOR SELECT
  TO anon, authenticated
  USING (bucket_id = 'solar-images');

DROP POLICY IF EXISTS "Solo admin sube imagenes solares" ON storage.objects;
CREATE POLICY "Solo admin sube imagenes solares"
  ON storage.objects
  FOR INSERT
  TO authenticated
  WITH CHECK (bucket_id = 'solar-images' AND public.is_solar_admin());

DROP POLICY IF EXISTS "Solo admin actualiza imagenes solares" ON storage.objects;
CREATE POLICY "Solo admin actualiza imagenes solares"
  ON storage.objects
  FOR UPDATE
  TO authenticated
  USING (bucket_id = 'solar-images' AND public.is_solar_admin())
  WITH CHECK (bucket_id = 'solar-images' AND public.is_solar_admin());

DROP POLICY IF EXISTS "Solo admin elimina imagenes solares" ON storage.objects;
CREATE POLICY "Solo admin elimina imagenes solares"
  ON storage.objects
  FOR DELETE
  TO authenticated
  USING (bucket_id = 'solar-images' AND public.is_solar_admin());

-- 6. Datos iniciales de ejemplo (solo se insertan si la tabla está vacía)
INSERT INTO public.solar_listings
  (title, category, price_usd, province, municipality, description, image_url, seller_name, whatsapp_phone, seller_type, rating, review_count, is_featured, is_verified, is_active)
SELECT * FROM (
  VALUES
    (
      'Combo Solar Híbrido 3.5 kW + LiFePO4 48V 100Ah',
      'Kits completos',
      3450.00,
      'La Habana',
      'Playa',
      'Incluye inversor híbrido 3.5 kW onda pura, batería LiFePO4 4.8 kWh con BMS, 4 paneles 550W, caja DC/AC y cables solares.',
      NULL::TEXT,
      'Energía Solar Cuba',
      '+5352001122',
      'Tienda',
      4.9,
      12,
      true,
      true,
      true
    ),
    (
      'Batería Litio LiFePO4 48V 100Ah (5.12 kWh)',
      'Baterías LiFePO4',
      1480.00,
      'La Habana',
      'Plaza de la Revolución',
      'Más de 6000 ciclos al 80% DoD, BMS integrado y garantía escrita.',
      NULL::TEXT,
      'Energía Solar Cuba',
      '+5352001122',
      'Tienda',
      4.8,
      8,
      true,
      true,
      true
    ),
    (
      'Panel Monocristalino 550W Half-Cell Tier 1',
      'Paneles solares',
      215.00,
      'Matanzas',
      'Cárdenas',
      'Alta eficiencia para el calor de Cuba, marco anodizado y conectores MC4.',
      NULL::TEXT,
      'Energía Solar Cuba',
      '+5352001122',
      'Tienda',
      4.8,
      10,
      false,
      true,
      true
    )
) AS seed(title, category, price_usd, province, municipality, description, image_url, seller_name, whatsapp_phone, seller_type, rating, review_count, is_featured, is_verified, is_active)
WHERE NOT EXISTS (SELECT 1 FROM public.solar_listings);
