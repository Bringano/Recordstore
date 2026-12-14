import { useParams } from "react-router"
import Container from "@/components/Container"

export default function ProductPage() {
    const { id } = useParams()

    return (
        <Container>
            <h1 className="font-display text-4xl font-extrabold uppercase">Skiva {id}</h1>
        </Container>
    )
}