import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "Get all books successfully"

    request {
        method GET()
        url "/books"
    }

    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body([])
    }
}