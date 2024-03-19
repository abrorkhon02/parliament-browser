\documentclass{article}
\usepackage[utf8]{inputenc}
\usepackage[T1]{fontenc}
\DeclareUnicodeCharacter{202F}{ }
\usepackage{hyperref}
\usepackage{geometry}
\usepackage{graphicx}

% Adjust sides of the Latex-Doc
\geometry{
left=2cm,
right=2cm,
top=2cm,
bottom=2cm,
}

\title{Sitzung Report}
\date{<#if pDate??>${pDate?string("yyyy-MM-dd")}<#else>Not Available</#if>}

\begin{document}

\maketitle

\section*{Sitzung Details}
\begin{itemize}
\item Sitzungsnummer: <#if iSitzungsnummer??>${iSitzungsnummer}<#else>N/A</#if>
\item Wahlperiode: <#if iWahlperiode??>${iWahlperiode}<#else>N/A</#if>
\item Sitzung Start: <#if pSitzungStart??>${pSitzungStart}<#else>N/A</#if>
\item Sitzung Ende: <#if pSitzungEnde??>${pSitzungEnde}<#else>N/A</#if>
\end{itemize}

\newpage
\section*{Inhaltsverzeichnis}
\tableofcontents
\newpage


\newpage
<#list tagesordnungen as tagesordnung>
    \section{${tagesordnung.eintrag}}
    <#list tagesordnung.pRedeListe as rede>
        \subsection*{Rede - ${rede.id}}
        \begin{itemize}
        \item Redner: ${rede.abgeordneter.vorname} ${rede.abgeordneter.name}
        \item Redner ID: ${rede.abgeordneter.id}
        <#if rede.abgeordneter.highestPriorityUrl != "notAvailable">
            \item Redner Bild URL: \href{${rede.abgeordneter.highestPriorityUrl}}{Link zum Bild}
            \item Redner Bild: \includegraphics[width=0.3\linewidth]{${rede.abgeordneter.filename}}
        <#else>
            \item Redner Bild URL: notAvailable
        </#if>
        %\item Redner Bild URL: ${rede.abgeordneter.highestPriorityUrl}
        \item Text: ${rede.text}
        \end{itemize}
        ~
    </#list>
</#list>

\end{document}