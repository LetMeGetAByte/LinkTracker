import { useCallback, useEffect, useMemo, useRef, useState, type MouseEvent, type PointerEvent } from 'react';
import { Box, IconButton, Stack } from '@mui/material';
import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';

import GeoCard from './GeoCard';
import type { DataPoint } from './types/DataPoint';
import type { DummyTimeData } from './types/DummyTimeData';

export interface GeoCardCarouselProps {
  data: DummyTimeData[];
}

const DRAG_THRESHOLD_PX = 4;

const PLACEHOLDER_COUNTRIES = [
  'United States',
  'Canada',
  'Mexico',
  'United Kingdom',
  'Germany',
  'France',
  'Japan',
  'Australia',
  'Brazil',
];

// placeholder logic to map ip to country
// should replace later with real geomapping
function ipToCountry(ip: string): string {
  let hash = 0;
  for (let i = 0; i < ip.length; i++) {
    hash = (hash * 31 + ip.charCodeAt(i)) >>> 0;
  }
  return PLACEHOLDER_COUNTRIES[hash % PLACEHOLDER_COUNTRIES.length];
}

export default function GeoCardCarousel({ data }: GeoCardCarouselProps) {
  const scrollRef = useRef<HTMLDivElement | null>(null);
  const dragRef = useRef({
    pointerDown: false,
    startX: 0,
    startScrollLeft: 0,
    moved: false,
  });
  const suppressClickRef = useRef(false);
  const [isDragging, setIsDragging] = useState(false);
  const [canScrollLeft, setCanScrollLeft] = useState(false);
  const [canScrollRight, setCanScrollRight] = useState(false);

  const countryCards = useMemo(() => {
    const clicksByCountry: Record<string, Record<string, number>> = {};
    const totalsByCountry: Record<string, number> = {};

    for (const dd of data) {
      const country = ipToCountry(dd.ip);
      clicksByCountry[country] = clicksByCountry[country] ?? {};
      clicksByCountry[country][dd.date] = (clicksByCountry[country][dd.date] ?? 0) + 1;
      totalsByCountry[country] = (totalsByCountry[country] ?? 0) + 1;
    }

    const uniqueDates = Array.from(new Set(data.map((d) => d.date))).sort(
      (a, b) => Date.parse(a) - Date.parse(b),
    );

    return Object.entries(clicksByCountry)
      .map(([country, dateCounts]) => {
        const points = uniqueDates.map((date): DataPoint => [date, dateCounts[date] ?? 0]);
        return {
          country,
          total: totalsByCountry[country] ?? 0,
          latestClicks: points[points.length - 1]?.[1] ?? 0,
          points,
        };
      })
      .sort((a, b) => (b.latestClicks - a.latestClicks) || (b.total - a.total));
  }, [data]);

  const updateScrollButtons = useCallback(() => {
    const el = scrollRef.current;
    if (!el) return;
    setCanScrollLeft(el.scrollLeft > 1);
    setCanScrollRight(el.scrollLeft + el.clientWidth < el.scrollWidth - 1);
  }, []);

  useEffect(() => {
    const el = scrollRef.current;
    if (!el) return;

    const observer = new ResizeObserver(() => {
      updateScrollButtons();
    });
    observer.observe(el);

    return () => observer.disconnect();
  }, [countryCards.length, updateScrollButtons]);

  const scrollByCard = (direction: -1 | 1) => {
    const el = scrollRef.current;
    if (!el) return;
    const firstCard = el.firstElementChild as HTMLElement | null;
    const gap = 8;
    const step = firstCard ? firstCard.offsetWidth + gap : 274;
    el.scrollBy({ left: direction * step, behavior: 'smooth' });
  };

  const handlePointerDown = (e: PointerEvent<HTMLDivElement>) => {
    if (e.pointerType !== 'mouse' || e.button !== 0) return;
    const el = scrollRef.current;
    if (!el) return;

    suppressClickRef.current = false;
    dragRef.current = {
      pointerDown: true,
      startX: e.clientX,
      startScrollLeft: el.scrollLeft,
      moved: false,
    };
  };

  const handlePointerMove = (e: PointerEvent<HTMLDivElement>) => {
    if (!dragRef.current.pointerDown) return;
    const el = scrollRef.current;
    if (!el) return;

    const dx = e.clientX - dragRef.current.startX;
    if (!dragRef.current.moved) {
      if (Math.abs(dx) < DRAG_THRESHOLD_PX) return;
      dragRef.current.moved = true;
      el.style.scrollSnapType = 'none';
      el.setPointerCapture(e.pointerId);
      setIsDragging(true);
    }

    el.scrollLeft = dragRef.current.startScrollLeft - dx;
  };

  const endDrag = (e: PointerEvent<HTMLDivElement>) => {
    if (!dragRef.current.pointerDown) return;
    const el = scrollRef.current;
    const wasMoved = dragRef.current.moved;

    dragRef.current.pointerDown = false;
    dragRef.current.moved = false;

    if (el) {
      if (el.hasPointerCapture(e.pointerId)) {
        el.releasePointerCapture(e.pointerId);
      }
      el.style.scrollSnapType = '';
    }

    if (wasMoved) {
      suppressClickRef.current = true;
      setIsDragging(false);
    }
  };

  const handleClickCapture = (e: MouseEvent<HTMLDivElement>) => {
    if (suppressClickRef.current) {
      e.preventDefault();
      e.stopPropagation();
      suppressClickRef.current = false;
    }
  };

  if (countryCards.length === 0) {
    return null;
  }

  return (
    <Stack
      direction="row"
      spacing={0.5}
      sx={{ width: '100%', alignItems: 'center' }}
    >
      <IconButton
        aria-label="Previous countries"
        size="small"
        onClick={() => scrollByCard(-1)}
        disabled={!canScrollLeft}
      >
        <ChevronLeftIcon />
      </IconButton>

      <Box
        ref={scrollRef}
        onScroll={updateScrollButtons}
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={endDrag}
        onPointerCancel={endDrag}
        onClickCapture={handleClickCapture}
        sx={{
          display: 'flex',
          gap: 1,
          flex: 1,
          minWidth: 0,
          overflowX: 'auto',
          scrollSnapType: 'x mandatory',
          py: .5,
          userSelect: 'none',
          cursor: isDragging ? 'grabbing' : 'grab',
          scrollbarWidth: 'none',
          '&::-webkit-scrollbar': { display: 'none' },
        }}
      >
        {countryCards.map(({ country, points }) => (
          <Box
            key={country}
            sx={{
              flexGrow: 1,
              flexShrink: 0,
              flexBasis: {
                xs: '100%',
                sm: 'calc((100% - 8px) / 2)',
                md: 'calc((100% - 16px) / 3)',
                lg: 'calc((100% - 24px) / 4)',
              },
              minWidth: 0,
              scrollSnapAlign: 'start',
              pointerEvents: isDragging ? 'none' : 'auto'
            }}
          >
            <GeoCard country={country} data={points} />
          </Box>
        ))}
      </Box>

      <IconButton
        aria-label="Next countries"
        size="small"
        onClick={() => scrollByCard(1)}
        disabled={!canScrollRight}
      >
        <ChevronRightIcon />
      </IconButton>
    </Stack>
  );
}
