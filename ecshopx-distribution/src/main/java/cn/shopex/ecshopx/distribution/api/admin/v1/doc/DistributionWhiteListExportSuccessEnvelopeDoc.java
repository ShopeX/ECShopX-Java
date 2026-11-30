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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出白名单成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * DistributorWhiteListController:289-291）。data 恒 1 键 status=true。
 * 副作用：{@code DistributorWhiteListExportService.exportWhiteList} 构建过滤条件后**异步派发**导出文件任务
 * （DistributorWhiteListExportFileJobDispatchPublisher.publish）；整个服务体 try/catch(Exception) 吞异常仅 log.warn，
 * 故过滤解析/派发失败均不改变响应——本端点恒返回 status:true（无 Dingo 业务失败形态）。本方法无 @Activated。
 */
@Schema(name = "DistributionWhiteListExportSuccessEnvelope")
public class DistributionWhiteListExportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "导出受理结果（恒 1 键）")
	public DistributionWhiteListExportDataDoc data;

	@Schema(name = "DistributionWhiteListExportData")
	public static class DistributionWhiteListExportDataDoc {

		@Schema(description = "固定 true（任务已受理；异步派发失败也返回 true）", example = "true")
		public Boolean status;
	}
}