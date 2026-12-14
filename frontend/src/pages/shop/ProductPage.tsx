import { useParams } from "react-router"

export default function ProductPage() {
    const { id } = useParams()

    return <h1 className="font-display text-4xl font-extrabold uppercase">Skiva {id}</h1>
}