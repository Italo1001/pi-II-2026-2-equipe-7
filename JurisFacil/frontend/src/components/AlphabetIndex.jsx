import { useEffect, useState } from 'react';
import { letraAtual } from '../utils/letraAtual';

// Linha de leitura: um pouco abaixo do cabeçalho fixo (80 px).
const LINHA = 140;

export default function AlphabetIndex({ terms }) {
  const available = new Set(terms.map((t) => t.letter));
  const chave = [...available].sort().join('');
  const [ativa, setAtiva] = useState(null);

  // Acompanha a rolagem e destaca a letra que está sendo lida.
  useEffect(() => {
    const letras = chave.split('').filter(Boolean);
    let quadro = 0;
    function medir() {
      quadro = 0;
      const indice = document.getElementById('dicionario');
      // Depois do fim do índice de termos, nenhuma letra fica acesa.
      if (indice && indice.getBoundingClientRect().bottom < LINHA) {
        setAtiva(null);
        return;
      }
      const secoes = letras
        .map((letra) => ({ letra, el: document.getElementById(`letra-${letra}`) }))
        .filter(({ el }) => el)
        .map(({ letra, el }) => ({ letra, topo: el.getBoundingClientRect().top }));
      setAtiva(letraAtual(secoes, LINHA));
    }
    function aoRolar() {
      if (!quadro) quadro = requestAnimationFrame(medir);
    }
    medir();
    window.addEventListener('scroll', aoRolar, { passive: true });
    window.addEventListener('resize', aoRolar);
    return () => {
      window.removeEventListener('scroll', aoRolar);
      window.removeEventListener('resize', aoRolar);
      cancelAnimationFrame(quadro);
    };
  }, [chave]);

  return (
    // Ocupa só o espaço abaixo do cabeçalho fixo (80 px) e encolhe as letras em telas baixas:
    // as 26 sempre cabem, sem ficar atrás do cabeçalho nem sair da tela.
    <aside
      aria-label="Índice alfabético"
      className="pointer-events-none fixed bottom-3 right-2 top-[5.75rem] z-30 hidden items-center xl:flex"
    >
      <div className="pointer-events-auto border border-[#D4D1CC] bg-[#F9F8F6]/95 py-1.5 shadow-[0_6px_24px_rgba(26,28,30,0.07)] backdrop-blur-sm">
      {'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('').map((letter) =>
        available.has(letter) ? (
          <a
            key={letter}
            href={`#letra-${letter}`}
            aria-current={ativa === letter ? 'location' : undefined}
            className={`grid h-[min(1.75rem,calc((100dvh-7.5rem)/26))] w-8 place-items-center text-[10px] font-semibold transition-[background-color,color,transform] duration-300 ease-out motion-reduce:transition-none ${
              ativa === letter
                ? 'scale-110 bg-[#1A1C1E] text-white'
                : 'text-[#8C7356] hover:scale-110 hover:bg-[#EEEAE4] hover:text-[#1A1C1E]'
            }`}
          >
            {letter}
          </a>
        ) : (
          <span
            key={letter}
            className="grid h-[min(1.75rem,calc((100dvh-7.5rem)/26))] w-8 place-items-center text-[10px] text-[#C4C0BA]"
          >
            {letter}
          </span>
        )
      )}
      </div>
    </aside>
  );
}
