package assertion;

import io.restassured.response.Response;
import org.assertj.core.api.AbstractAssert;

public class GoodsApiAssert extends AbstractAssert<GoodsApiAssert, Response> {

    public  GoodsApiAssert(Response actual){
        super(actual, GoodsApiAssert.class);
    }

//    public GoodsApiAssert emptyListISOK(){
//        BasicApiAssert.assertThat(actual)
//                .statusCodeIsEqual(200)
//                .bodyFieldExsists("data")
//                .listIsEmpty("data.result");
//
//        return this;
//    }


}
