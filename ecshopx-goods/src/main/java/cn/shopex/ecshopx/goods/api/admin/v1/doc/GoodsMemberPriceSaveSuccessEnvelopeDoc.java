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
 * 仅 OpenAPI 文档；保存会员价成功信封（标准 ApiResult，MemberPriceController.saveMemberPrice）。
 * data 固定 {status:true}。
 * 副作用（事务）：先删 member_price（company_id + mprice 键 item_id 集）后逐 SKU 插入（mprice 元转分编码存储）；
 * start_num 正数时更新 items.start_num；提交后搜索索引 upsert 扇出；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsMemberPriceSaveSuccessEnvelope")
public class GoodsMemberPriceSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果")
	public GoodsMemberPriceSaveDataDoc data;

	@Schema(name = "GoodsMemberPriceSaveData")
	public static class GoodsMemberPriceSaveDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}