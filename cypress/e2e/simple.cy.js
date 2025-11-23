describe('My First Test', () => {
  it('visits a website', () => {
    cy.visit('https://cbc.ca');
    cy.contains('CBC');
  });
});