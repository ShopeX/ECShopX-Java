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
 * 仅 OpenAPI 文档；删除拼团业务失败信封（HTTP 仍 200）：
 * PromotionGroupsActivityDeleteService / PromotionGroupsActivityDeleteWritesService 抛 message-only ResourceException，
 * 类级 resource=DINGO → GlobalExceptionHandler.dingoStyleError → {"data":{message,status_code:422}}（**无 code 键**）。
 * 文案本地化 promotions.groups.no_update_data_found（缺省 zh-CN「未查询到更新数据」）。
 */
@Schema(name = "PromotionsGroupsDeleteBizFailEnvelope")
public class PromotionsGroupsDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsGroupsDeleteBizFailDataDoc data;

}