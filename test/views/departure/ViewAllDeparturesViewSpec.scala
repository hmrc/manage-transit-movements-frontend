/*
 * Copyright 2023 HM Revenue & Customs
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

package views.departure

import forms.DeparturesSearchFormProvider
import org.scalacheck.Arbitrary.arbitrary
import play.api.data.Form
import play.twirl.api.HtmlFormat
import viewModels.departure.{ViewAllDepartureMovementsViewModel, ViewDeparture}
import views.behaviours.{MovementsTableViewBehaviours, PaginationViewBehaviours, SearchViewBehaviours}
import views.html.departure.ViewAllDeparturesView

class ViewAllDeparturesViewSpec
    extends MovementsTableViewBehaviours[ViewDeparture]
    with SearchViewBehaviours
    with PaginationViewBehaviours[ViewDeparture, ViewAllDepartureMovementsViewModel] {

  override def form: Form[Option[String]] = new DeparturesSearchFormProvider()()

  override val viewModel: ViewAllDepartureMovementsViewModel =
    arbitraryViewAllDepartureMovementsViewModel.arbitrary.sample.value

  override def buildViewModel(
      totalNumberOfItems: Int,
      currentPage: Int,
      numberOfItemsPerPage: Int
  ): ViewAllDepartureMovementsViewModel =
    viewModel.copy(
      items = {
        def departure: ViewDeparture = arbitrary[ViewDeparture].sample.value
        Seq.fill(totalNumberOfItems)(departure)
      },
      currentPage = currentPage,
      numberOfItemsPerPage = numberOfItemsPerPage,
      totalNumberOfItems = totalNumberOfItems
    )

  override val prefix: String = "viewDepartureDeclarations"

  override val movementsPerPage: Int = paginationAppConfig.numberOfMovements

  override val viewMovements: Seq[ViewDeparture] = viewModel.items

  override def viewWithSpecificPagination(viewModel: ViewAllDepartureMovementsViewModel): HtmlFormat.Appendable =
    viewWithSpecificPagination(form, viewModel)

  override def viewWithSpecificSearchResults(
      numberOfSearchResults: Int,
      currentPage: Int,
      numberOfItemsPerPage: Int,
      searchParam: Option[String]
  ): HtmlFormat.Appendable =
    viewWithSpecificPagination(
      form.fill(searchParam),
      viewModel.copy(
        items = {
          def departure: ViewDeparture = arbitrary[ViewDeparture].sample.value
          Seq.fill(numberOfSearchResults)(departure)
        },
        currentPage = currentPage,
        numberOfItemsPerPage = numberOfItemsPerPage,
        searchParam = searchParam,
        totalNumberOfItems = numberOfSearchResults
      )
    )

  private def viewWithSpecificPagination(
      form: Form[Option[String]],
      viewModel: ViewAllDepartureMovementsViewModel
  ): HtmlFormat.Appendable =
    applyView(form, viewModel)

  override def applyView(form: Form[Option[String]]): HtmlFormat.Appendable =
    applyView(form, viewModel)

  private def applyView(
      form: Form[Option[String]],
      viewModel: ViewAllDepartureMovementsViewModel
  ): HtmlFormat.Appendable =
    injector
      .instanceOf[ViewAllDeparturesView]
      .apply(form, viewModel)(fakeRequest, messages)

  behave.like(pageWithFullWidth())

  behave.like(pageWithTitle(viewModel.title))

  behave.like(pageWithBackLink())

  behave.like(pageWithHeading(viewModel.heading))

  behave.like(pageWithInsetText("Reload this page for the latest status updates."))

  behave.like(
    pageWithLink(
      id = "make-departure-declaration",
      expectedText = "Make a departure declaration",
      expectedHref = frontendAppConfig.departure
    )
  )

  behave.like(
    pageWithSearch(
      "Search by Local Reference Number (LRN)",
      "No results found",
      viewModel.numberOfItemsPerPage
    )
  )

  behave.like(pageWithPagination())

  behave.like(pageWithMovementsData("Local Reference Number (LRN)"))

  behave.like(
    pageWithLink(
      id = "go-to-manage-transit-movements",
      expectedText = "Manage your transit movements",
      expectedHref = controllers.routes.WhatDoYouWantToDoController.onPageLoad().url
    )
  )

}
