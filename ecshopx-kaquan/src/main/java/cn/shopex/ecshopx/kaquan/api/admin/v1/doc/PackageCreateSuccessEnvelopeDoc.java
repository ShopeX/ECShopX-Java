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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；创建卡券包成功信封（标准 ApiResult，PackageController.createPackage）。
 * data 固定 {status:true}。副作用（事务）：插入 card_package（get_num=0、row_status=1）；多语言切片写入；
 * 逐项插入 card_package_items（card_id/give_num）；插入后无有效 package_id → Resource「数据创建失败，请稍后重试」（回滚）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "PackageCreateSuccessEnvelope")
public class PackageCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "创建结果")
	public PackageCreateDataDoc data;

	@Schema(name = "PackageCreateData")
	public static class PackageCreateDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}