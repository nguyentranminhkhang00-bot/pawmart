$ErrorActionPreference = "Stop"
$outDir = Join-Path (Get-Location) "public\images\products"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$palettes = @(
  @{ a = "#054CFF"; b = "#3B76FF"; soft = "#E8EEFF" },
  @{ a = "#0E9F6E"; b = "#3DDC97"; soft = "#E6FAF1" },
  @{ a = "#F59E0B"; b = "#FBBF24"; soft = "#FFF6E5" },
  @{ a = "#DB2777"; b = "#F472B6"; soft = "#FDEDF6" },
  @{ a = "#7C3AED"; b = "#A78BFA"; soft = "#F1EBFE" },
  @{ a = "#0E7490"; b = "#22D3EE"; soft = "#E6F8FB" },
  @{ a = "#DC2626"; b = "#FB7185"; soft = "#FDECEC" },
  @{ a = "#4D7C0F"; b = "#84CC16"; soft = "#F1F9E3" }
)

$items = @(
  @{ t = "bag";    label = "CAT FOOD";  sub = "NUTRITION" },
  @{ t = "bag";    label = "CAT FOOD";  sub = "OCEAN FISH" },
  @{ t = "bag";    label = "CAT FOOD";  sub = "INDOOR 27" },
  @{ t = "bag";    label = "CAT FOOD";  sub = "SEAFOOD" },
  @{ t = "bag";    label = "CAT FOOD";  sub = "ALL STAGES" },
  @{ t = "bag";    label = "CAT FOOD";  sub = "TOPPING" },
  @{ t = "can";    label = "PATE";      sub = "GRAVY 70g" },
  @{ t = "can";    label = "PATE";      sub = "WET FOOD" },
  @{ t = "can";    label = "PATE";      sub = "MR VET" },
  @{ t = "can";    label = "PATE";      sub = "LON 400g" },
  @{ t = "bag";    label = "DOG FOOD";  sub = "ADULT" },
  @{ t = "bag";    label = "DOG FOOD";  sub = "MINI ADULT" },
  @{ t = "bag";    label = "DOG FOOD";  sub = "SMARTHEART" },
  @{ t = "bag";    label = "DOG FOOD";  sub = "ALPHA PET" },
  @{ t = "can";    label = "PATE";      sub = "DOG 400g" },
  @{ t = "can";    label = "PATE";      sub = "BEEF" },
  @{ t = "sausage";label = "SAUSAGE";   sub = "12 PACK" },
  @{ t = "bottle"; label = "SHAMPOO";   sub = "KIT CAT" },
  @{ t = "wipes";  label = "WET WIPES"; sub = "80 SHEETS" },
  @{ t = "bottle"; label = "PERFUME";   sub = "100ml" },
  @{ t = "toy";    label = "TOY";       sub = "MOUSE" },
  @{ t = "collar"; label = "COLLAR";    sub = "SIZE M" },
  @{ t = "tree";   label = "CAT TREE";  sub = "3 LEVELS" },
  @{ t = "bed";    label = "PET BED";   sub = "SIZE M" }
)

function Paw($cx, $cy, $s, $color, $opacity) {
  $pad = @(
    @{ x = -0.30; y = 0.22; r = 0.155 },
    @{ x = -0.10; y = 0.10; r = 0.16 },
    @{ x = 0.10; y = 0.10; r = 0.16 },
    @{ x = 0.30; y = 0.22; r = 0.155 }
  )
  $parts = @()
  $parts += "<ellipse cx=""$cx"" cy=""$cy"" rx=""$([math]::Round(0.40*$s,1))"" ry=""$([math]::Round(0.30*$s,1))"" fill=""$color"" opacity=""$opacity""/>"
  foreach ($p in $pad) {
    $parts += "<circle cx=""$([math]::Round($cx + $p.x*$s,1))"" cy=""$([math]::Round($cy - $p.y*$s,1))"" r=""$([math]::Round($p.r*$s,1))"" fill=""$color"" opacity=""$opacity""/>"
  }
  return ($parts -join "")
}

$index = 0
foreach ($item in $items) {
  $index++
  $pal = $palettes[($index - 1) % $palettes.Count]
  $elem = ""
  $shadow = "<ellipse cx=""300"" cy=""502"" rx=""150"" ry=""22"" fill=""#0B1633"" opacity=""0.10""/>"

  switch ($item.t) {
    "bag" {
      $elem = @"
<g filter="url(#soft)">
  <rect x="252" y="132" width="96" height="26" rx="8" fill="$($pal.b)" opacity="0.65"/>
  <path d="M246 156 H354 L372 470 Q373 486 356 486 H244 Q227 486 228 470 Z" fill="url(#body)"/>
  <path d="M246 156 H354 L357 214 H243 Z" fill="#0B1633" opacity="0.10"/>
  <rect x="246" y="262" width="108" height="132" rx="16" fill="#FFFFFF" opacity="0.94"/>
  $(Paw 300 300 46 $pal.a 1)
  <text x="300" y="352" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="22" font-weight="700" fill="#262B40">PAWMART</text>
  <text x="300" y="374" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="13" font-weight="600" fill="#626784">$($item.label)</text>
  <rect x="252" y="412" width="96" height="9" rx="4.5" fill="#FFFFFF" opacity="0.35"/>
  <rect x="262" y="430" width="76" height="7" rx="3.5" fill="#FFFFFF" opacity="0.22"/>
</g>
"@
    }
    "can" {
      $elem = @"
<g filter="url(#soft)">
  <ellipse cx="300" cy="176" rx="112" ry="28" fill="$($pal.b)"/>
  <path d="M188 176 V432 A112 28 0 0 0 412 432 V176 Z" fill="url(#body)"/>
  <ellipse cx="300" cy="176" rx="112" ry="28" fill="none" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="4"/>
  <ellipse cx="300" cy="176" rx="86" ry="19" fill="#FFFFFF" opacity="0.25"/>
  <path d="M188 224 H412 V386 H188 Z" fill="#FFFFFF" opacity="0.94"/>
  $(Paw 300 268 40 $pal.a 1)
  <text x="300" y="320" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="20" font-weight="700" fill="#262B40">PAWMART</text>
  <text x="300" y="342" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="13" font-weight="600" fill="#626784">$($item.sub)</text>
  <rect x="188" y="404" width="224" height="10" fill="#FFFFFF" opacity="0.20"/>
</g>
"@
    }
    "sausage" {
      $elem = @"
<g filter="url(#soft)">
  <rect x="150" y="300" width="300" height="52" rx="26" fill="url(#body)"/>
  <rect x="150" y="300" width="300" height="52" rx="26" fill="#0B1633" opacity="0.06"/>
  <circle cx="204" cy="326" r="24" fill="#FFFFFF" opacity="0.9"/>
  $(Paw 204 326 20 $pal.a 1)
  <text x="330" y="334" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="17" font-weight="700" fill="#FFFFFF">PAWMART</text>
  <rect x="176" y="240" width="248" height="40" rx="20" fill="url(#body)" opacity="0.85"/>
  <rect x="200" y="378" width="200" height="40" rx="20" fill="url(#body)" opacity="0.7"/>
  <text x="300" y="466" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="15" font-weight="600" fill="#626784">$($item.sub)</text>
</g>
"@
    }
    "bottle" {
      $elem = @"
<g filter="url(#soft)">
  <rect x="270" y="126" width="60" height="52" rx="12" fill="$($pal.a)"/>
  <rect x="278" y="176" width="44" height="42" rx="8" fill="$($pal.b)" opacity="0.8"/>
  <path d="M238 220 H362 V454 Q362 476 338 476 H262 Q238 476 238 454 Z" fill="url(#body)"/>
  <rect x="238" y="300" width="124" height="112" fill="#FFFFFF" opacity="0.94"/>
  $(Paw 300 334 34 $pal.a 1)
  <text x="300" y="374" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="17" font-weight="700" fill="#262B40">PAWMART</text>
  <text x="300" y="394" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="12" font-weight="600" fill="#626784">$($item.label)</text>
  <rect x="252" y="440" width="96" height="7" rx="3.5" fill="#FFFFFF" opacity="0.28"/>
</g>
"@
    }
    "wipes" {
      $elem = @"
<g filter="url(#soft)">
  <rect x="196" y="210" width="208" height="270" rx="26" fill="url(#body)"/>
  <rect x="222" y="240" width="156" height="120" rx="16" fill="#FFFFFF" opacity="0.94"/>
  $(Paw 300 276 34 $pal.a 1)
  <text x="300" y="330" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="18" font-weight="700" fill="#262B40">PAWMART</text>
  <rect x="246" y="342" width="108" height="6" rx="3" fill="$($pal.a)" opacity="0.35"/>
  <rect x="240" y="392" width="120" height="10" rx="5" fill="#FFFFFF" opacity="0.35"/>
  <ellipse cx="300" cy="210" rx="104" ry="20" fill="#FFFFFF" opacity="0.55"/>
  <rect x="286" y="192" width="28" height="26" rx="8" fill="$($pal.b)" opacity="0.9"/>
</g>
"@
    }
    "toy" {
      $elem = @"
<g filter="url(#soft)">
  <circle cx="300" cy="330" r="130" fill="url(#body)"/>
  <path d="M210 252 A130 130 0 0 1 390 252" fill="none" stroke="#FFFFFF" stroke-opacity="0.35" stroke-width="18"/>
  <circle cx="262" cy="310" r="14" fill="#FFFFFF" opacity="0.85"/>
  <circle cx="344" cy="310" r="14" fill="#FFFFFF" opacity="0.85"/>
  <path d="M300 336 l18 34 h-36 z" fill="#FFFFFF" opacity="0.9"/>
  <path d="M220 400 q40 -34 80 0 q40 34 80 0" fill="none" stroke="#FFFFFF" stroke-opacity="0.6" stroke-width="10" stroke-linecap="round"/>
  <text x="300" y="498" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="14" font-weight="600" fill="#626784">$($item.sub)</text>
</g>
"@
    }
    "collar" {
      $elem = @"
<g filter="url(#soft)">
  <path d="M300 168 a132 132 0 1 0 0.1 0" fill="none" stroke="url(#body)" stroke-width="46"/>
  <path d="M300 168 a132 132 0 1 0 0.1 0" fill="none" stroke="#FFFFFF" stroke-opacity="0.22" stroke-width="46" stroke-dasharray="26 34"/>
  <circle cx="300" cy="470" r="30" fill="$($pal.a)"/>
  <circle cx="300" cy="470" r="17" fill="#FFD700"/>
  $(Paw 300 470 18 "#7C5A00" 0.7)
  <text x="300" y="196" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="15" font-weight="600" fill="#626784">$($item.sub)</text>
</g>
"@
    }
    "tree" {
      $elem = @"
<g filter="url(#soft)">
  <rect x="286" y="212" width="28" height="252" rx="10" fill="#A16207"/>
  <rect x="196" y="452" width="208" height="24" rx="10" fill="#A16207"/>
  <rect x="180" y="196" width="176" height="18" rx="9" fill="url(#body)"/>
  <rect x="230" y="300" width="150" height="18" rx="9" fill="url(#body)" opacity="0.9"/>
  <rect x="196" y="384" width="176" height="18" rx="9" fill="url(#body)" opacity="0.8"/>
  $(Paw 380 186 30 "#FFFFFF" 0.85)
  <circle cx="300" cy="250" r="26" fill="$($pal.soft)"/>
  <text x="300" y="258" text-anchor="middle" font-size="26">🐈</text>
  <text x="300" y="150" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="15" font-weight="600" fill="#626784">$($item.sub)</text>
</g>
"@
    }
    "bed" {
      $elem = @"
<g filter="url(#soft)">
  <ellipse cx="300" cy="420" rx="172" ry="66" fill="url(#body)"/>
  <ellipse cx="300" cy="404" rx="172" ry="60" fill="$($pal.b)" opacity="0.45"/>
  <ellipse cx="300" cy="392" rx="132" ry="42" fill="#FFFFFF" opacity="0.92"/>
  <ellipse cx="300" cy="392" rx="104" ry="30" fill="$($pal.soft)"/>
  $(Paw 300 390 42 $pal.a 0.55)
  <text x="300" y="300" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="16" font-weight="600" fill="#626784">$($item.sub)</text>
  <text x="300" y="500" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="13" font-weight="600" fill="#626784">COMFORT • SOFT • WASHABLE</text>
</g>
"@
    }
  }

  $svg = @"
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 600" width="600" height="600" role="img">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="$($pal.soft)"/>
      <stop offset="1" stop-color="#FFFFFF"/>
    </linearGradient>
    <linearGradient id="body" x1="0" y1="0" x2="0.4" y2="1">
      <stop offset="0" stop-color="$($pal.b)"/>
      <stop offset="1" stop-color="$($pal.a)"/>
    </linearGradient>
    <radialGradient id="glow" cx="0.5" cy="0.4" r="0.6">
      <stop offset="0" stop-color="#FFFFFF" stop-opacity="0.95"/>
      <stop offset="1" stop-color="#FFFFFF" stop-opacity="0"/>
    </radialGradient>
    <filter id="soft" x="-30%" y="-30%" width="160%" height="160%">
      <feDropShadow dx="0" dy="14" stdDeviation="16" flood-color="$($pal.a)" flood-opacity="0.22"/>
    </filter>
  </defs>
  <rect width="600" height="600" fill="url(#bg)"/>
  <circle cx="300" cy="300" r="230" fill="url(#glow)"/>
  <circle cx="300" cy="300" r="205" fill="#FFFFFF" opacity="0.55"/>
  $shadow
  $elem
  <text x="300" y="562" text-anchor="middle" font-family="Asap, Arial, sans-serif" font-size="12" letter-spacing="3" fill="#9AA0B8">PAWMART • PET SUPPLIES</text>
</svg>
"@
  [System.IO.File]::WriteAllText((Join-Path $outDir ("p{0}.svg" -f $index)), $svg, (New-Object System.Text.UTF8Encoding($false)))
}

$favicon = @"
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64" width="64" height="64">
  <rect width="64" height="64" rx="16" fill="#054CFF"/>
  <g fill="#FFFFFF">
    <ellipse cx="32" cy="37" rx="11.5" ry="9"/>
    <circle cx="18" cy="24" r="5.2"/>
    <circle cx="26" cy="18.5" r="5.2"/>
    <circle cx="38" cy="18.5" r="5.2"/>
    <circle cx="46" cy="24" r="5.2"/>
  </g>
</svg>
"@
[System.IO.File]::WriteAllText((Join-Path (Get-Location) "public\favicon.svg"), $favicon, (New-Object System.Text.UTF8Encoding($false)))

Write-Output "generated $index product images + favicon"
