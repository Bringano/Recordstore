export default function FormAlert({ title, text }: { title: string; text: string }) {
    return (
        <div role="alert" className="mb-6 border-[1.5px] border-orange bg-error-bg p-4">
            <p className="font-display text-xl font-bold uppercase">{title}</p>
            <p className="mt-1 text-sm">{text}</p>
        </div>
    )
}