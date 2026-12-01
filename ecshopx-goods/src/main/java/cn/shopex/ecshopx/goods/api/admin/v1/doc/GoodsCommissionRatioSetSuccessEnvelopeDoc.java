/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；佣金费率成功信封（标准 ApiResult，ItemsController.setCommissionRatio）。
 * data 固定 {status:true}。
 * 副作用（事务）：items_commission 按 company_id+rel_id(goods_id)+type=goods upsert
 * （commission_type="1" 比例，commission_conf={"commission":百分比两位小数×100}；更新行数 0 → 未查询到更新数据）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsCommissionRatioSetSuccessEnvelope")
public class GoodsCommissionRatioSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果")
	public GoodsCommissionRatioSetDataDoc data;

	@Schema(name = "GoodsCommissionRatioSetData")
	public static class GoodsCommissionRatioSetDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}