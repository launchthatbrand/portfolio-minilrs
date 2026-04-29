import type { ButtonHTMLAttributes } from "react";

import { cn } from "@/lib/utils";

type Variant = "default" | "secondary" | "destructive" | "ghost";

const variantClass: Record<Variant, string> = {
  default:
    "bg-sky-500 text-slate-950 hover:bg-sky-400 focus-visible:ring-sky-300",
  secondary:
    "bg-slate-800 text-slate-100 hover:bg-slate-700 focus-visible:ring-slate-300",
  destructive:
    "bg-rose-600 text-rose-50 hover:bg-rose-500 focus-visible:ring-rose-300",
  ghost:
    "bg-transparent text-slate-100 hover:bg-slate-800 focus-visible:ring-slate-300",
};

type ButtonProps = ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: Variant;
};

export const Button = ({
  className,
  variant = "default",
  ...props
}: ButtonProps) => (
  <button
    className={cn(
      "inline-flex h-9 items-center justify-center rounded-md px-4 text-sm font-medium transition focus-visible:outline-none focus-visible:ring-2 disabled:cursor-not-allowed disabled:opacity-50",
      variantClass[variant],
      className,
    )}
    {...props}
  />
);
