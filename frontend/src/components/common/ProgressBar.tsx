interface ProgressBarProps {
  value: number;
  className?: string;
}

export const ProgressBar = ({ value, className = '' }: ProgressBarProps) => {
  const percentage = Math.min(Math.max(value, 0), 100);

  // Couleur dynamique selon le pourcentage
  const getColorClass = () => {
    if (percentage === 100) return 'bg-green-600';
    if (percentage >= 70) return 'bg-blue-600';
    if (percentage >= 40) return 'bg-yellow-500';
    return 'bg-red-500';
  };

  return (
    <div className={`w-full bg-gray-200 rounded-full h-3 ${className}`}>
      <div
        className={`${getColorClass()} h-3 rounded-full transition-all duration-500 ease-in-out`}
        style={{ width: `${percentage}%` }}
      />
    </div>
  );
};

