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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；同步成员到导购成功信封（标准 ApiResult）。
 * 副作用：按手机号（加密匹配）upsert shop_salesperson（shopping_guide）+ 重建 shops_rel_salesperson 绑定（事务）；name/mobile 加密落库。
 * @Activated(routeAlias="workwechat.report.salesperson.sync")；**方法级 DINGO/DINGO_400**；POST 触发类级 @ShopLog。
 */
@Schema(name = "WorkWechatSyncSalespersonSuccessEnvelope")
public class WorkWechatSyncSalespersonSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键：update_salesperson_reulst / create_salesperson_result）")
	public WorkWechatSyncSalespersonDataDoc data;
}
