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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；一键核销成功信封（标准 ApiResult；data 恒 {status:true}）。
 * 副作用：逐单 orderZitiWriteoffForChief（**每单独立事务**：三状态 DONE + 售后窗口 + 过程日志「团长自提核销成功」+ 提交后 ERP/trade dispatch）；**中途失败已核销单不回滚**。无待核销单 → 空循环仍 true。
 */
@Schema(name = "CommunityBatchWriteoffSuccessEnvelope")
public class CommunityBatchWriteoffSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "恒 {status:true}")
	public CommunityBatchWriteoffDataDoc data;
}
