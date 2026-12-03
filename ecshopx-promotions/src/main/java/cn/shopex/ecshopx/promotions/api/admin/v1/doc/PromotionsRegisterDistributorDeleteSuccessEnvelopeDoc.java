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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除注册促销成功信封（标准 ApiResult，RegisterController.deleteRegister）。
 * data 恒 1 键 status=true（复用 PromotionsRegisterConfigSaveData）。
 * 副作用（@Transactional）：**物理 DELETE** register_promotions（company+distributor 类型+id；0 行 → 嵌入 500 回滚）+
 * DELETE distributor_promotions 关联（promotion_type=register）；无异步任务。DELETE 触发 @ShopLog。
 * @Activated(routeAlias="promotions.register.get"（删除端点复用读取别名）)。
 */
@Schema(name = "PromotionsRegisterDistributorDeleteSuccessEnvelope")
public class PromotionsRegisterDistributorDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 status=true）")
	public PromotionsRegisterConfigSaveSuccessEnvelopeDoc.PromotionsRegisterConfigSaveDataDoc data;
}